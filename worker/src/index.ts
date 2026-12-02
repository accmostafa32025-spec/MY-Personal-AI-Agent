export interface Env {
  APP_ACCESS_TOKEN: string;
  OPENAI_API_KEY?: string;
  GEMINI_API_KEY?: string;
  OPENAI_MODEL?: string;
  GEMINI_MODEL?: string;
}

type ChatMessage = { role: "user" | "assistant"; content: string };
type ChatRequest = {
  provider?: "openai" | "gemini";
  messages?: ChatMessage[];
};

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "POST, GET, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, Authorization",
  "Access-Control-Max-Age": "86400",
};

function json(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json; charset=utf-8" },
  });
}

function safeEqual(a: string, b: string): boolean {
  const encoder = new TextEncoder();
  const aa = encoder.encode(a);
  const bb = encoder.encode(b);
  if (aa.length !== bb.length) return false;
  let diff = 0;
  for (let i = 0; i < aa.length; i++) diff |= aa[i] ^ bb[i];
  return diff === 0;
}

function buildPrompt(messages: ChatMessage[]): string {
  const history = messages.map((m) =>
    `${m.role === "user" ? "المستخدم" : "MY"}: ${m.content.trim()}`
  ).join("\n");
  return [
    "أنت MY، مساعد شخصي ذكي. أجب باللغة التي يستخدمها المستخدم، وفضّل العربية عند استخدامها.",
    "كن واضحًا وعمليًا، ولا تدّع تنفيذ إجراء خارج المحادثة ما لم يحدث فعليًا.",
    "إذا لم تعرف معلومة فقل ذلك بوضوح.",
    "",
    history,
    "MY:",
  ].join("\n");
}

async function callOpenAI(env: Env, prompt: string): Promise<string> {
  if (!env.OPENAI_API_KEY) throw new Error("OPENAI_NOT_CONFIGURED");
  const response = await fetch("https://api.openai.com/v1/responses", {
    method: "POST",
    headers: {
      "Authorization": `Bearer ${env.OPENAI_API_KEY}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      model: env.OPENAI_MODEL || "gpt-6.2-astra",
      input: prompt,
      max_output_tokens: 1200,
      store: false,
    }),
  });
  if (!response.ok) throw new Error(`OPENAI_UPSTREAM_${response.status}`);
  const data = await response.json() as {
    output?: Array<{ content?: Array<{ type?: string; text?: string }> }>;
  };
  const text = data.output?.flatMap((item) => item.content || [])
    .filter((item) => item.type === "output_text")
    .map((item) => item.text || "")
    .join("\n").trim();
  if (!text) throw new Error("EMPTY_MODEL_RESPONSE");
  return text;
}

async function callGemini(env: Env, prompt: string): Promise<string> {
  if (!env.GEMINI_API_KEY) throw new Error("GEMINI_NOT_CONFIGURED");
  const response = await fetch("https://generativelanguage.googleapis.com/v1beta/interactions", {
    method: "POST",
    headers: {
      "x-goog-api-key": env.GEMINI_API_KEY,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      model: env.GEMINI_MODEL || "gemini-3.8-flash",
      input: prompt,
    }),
  });
  if (!response.ok) throw new Error(`GEMINI_UPSTREAM_${response.status}`);
  const data = await response.json() as {
    output_text?: string;
    steps?: Array<{ type?: string; content?: Array<{ type?: string; text?: string }> }>;
  };
  // The REST API returns the Interaction steps; output_text is an SDK convenience field.
  const text = (data.output_text || data.steps
    ?.filter((step) => step.type === "model_output")
    .flatMap((step) => step.content || [])
    .filter((item) => item.type === "text")
    .map((item) => item.text || "")
    .join("\\n") || "").trim();
  if (!text) throw new Error("EMPTY_MODEL_RESPONSE");
  return text;
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders });
    }
    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health") {
      return json({ ok: true, service: "my-personal-ai-agent-api", version: "0.1.0" });
    }
    if (request.method !== "POST" || url.pathname !== "/v1/chat") {
      return json({ error: "NOT_FOUND" }, 404);
    }
    if (!env.APP_ACCESS_TOKEN) return json({ error: "SERVER_NOT_CONFIGURED" }, 503);
    const authorization = request.headers.get("Authorization") || "";
    const suppliedToken = authorization.startsWith("Bearer ") ? authorization.slice(7) : "";
    if (!safeEqual(suppliedToken, env.APP_ACCESS_TOKEN)) {
      return json({ error: "UNAUTHORIZED" }, 401);
    }

    const raw = await request.text();
    if (raw.length > 20000) return json({ error: "REQUEST_TOO_LARGE" }, 413);

    let body: ChatRequest;
    try {
      body = JSON.parse(raw) as ChatRequest;
    } catch {
      return json({ error: "INVALID_JSON" }, 400);
    }

    const provider = body.provider || "gemini";
    if (provider !== "openai" && provider !== "gemini") {
      return json({ error: "UNSUPPORTED_PROVIDER" }, 400);
    }
    if (!Array.isArray(body.messages) || body.messages.length === 0 || body.messages.length > 12) {
      return json({ error: "INVALID_MESSAGES" }, 400);
    }
    const messages = body.messages;
    if (messages.some((m) =>
      !m || (m.role !== "user" && m.role !== "assistant") ||
      typeof m.content !== "string" || !m.content.trim() || m.content.length > 6000
    )) {
      return json({ error: "INVALID_MESSAGE_CONTENT" }, 400);
    }
    if (messages[messages.length - 1].role !== "user") {
      return json({ error: "LAST_MESSAGE_MUST_BE_USER" }, 400);
    }

    try {
      const prompt = buildPrompt(messages);
      const reply = provider === "openai"
        ? await callOpenAI(env, prompt)
        : await callGemini(env, prompt);
      return json({ reply, provider });
    } catch (error) {
      const message = error instanceof Error ? error.message : "UNKNOWN_ERROR";
      const status = message.includes("NOT_CONFIGURED") ? 503 : 502;
      // Do not return provider response bodies, keys, or internal exception details.
      return json({ error: status === 503 ? "PROVIDER_NOT_CONFIGURED" : "UPSTREAM_ERROR" }, status);
    }
  },
};
