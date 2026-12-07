export interface Env {
  GEMINI_API_KEY: string;
  GEMMA_MODEL?: string;
  ASSETS?: { fetch(request: Request): Promise<Response> };
}

interface ChatMessageInput {
  role: "user" | "model";
  text: string;
}

interface ChatRequestPayload {
  systemInstruction?: string;
  messages: ChatMessageInput[];
}

interface GeminiPart {
  text?: string;
  thought?: boolean;
}

interface GeminiResponse {
  candidates?: Array<{
    content?: {
      parts?: GeminiPart[];
    };
  }>;
  error?: {
    message?: string;
    code?: number;
  };
}

const DEFAULT_MODEL = "gemma-4-26b-a4b-it";
const MAX_PROMPT_CHARS = 4000;
const MAX_SYSTEM_INSTRUCTION_CHARS = 1500;
const RATE_LIMIT_WINDOW_MS = 60_000;
const RATE_LIMIT_MAX_REQUESTS = 30;

const ALLOWED_ORIGINS = new Set<string>([
  "https://zora.jesusdmedinac.com",
  "https://zora-community.pages.dev",
  "http://localhost:8080",
  "http://127.0.0.1:8080",
  "http://localhost:4321",
  "http://127.0.0.1:4321",
]);

const ipHits = new Map<string, { count: number; resetAt: number }>();

function resolveAllowedOrigin(origin: string | null): string | null {
  if (!origin) return null;
  if (ALLOWED_ORIGINS.has(origin)) return origin;
  return null;
}

function corsHeaders(origin: string | null): HeadersInit {
  const allowedOrigin = resolveAllowedOrigin(origin);
  return {
    ...(allowedOrigin ? { "Access-Control-Allow-Origin": allowedOrigin } : {}),
    "Access-Control-Allow-Methods": "POST, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type",
    "Vary": "Origin",
  };
}

function isRateLimited(ip: string, now: number): boolean {
  if (ipHits.size > 500) {
    for (const [key, val] of ipHits) {
      if (now >= val.resetAt) ipHits.delete(key);
    }
  }
  const entry = ipHits.get(ip);
  if (!entry || now >= entry.resetAt) {
    ipHits.set(ip, { count: 1, resetAt: now + RATE_LIMIT_WINDOW_MS });
    return false;
  }
  if (entry.count >= RATE_LIMIT_MAX_REQUESTS) {
    return true;
  }
  entry.count += 1;
  return false;
}

export async function handleChatRequest(request: Request, env: Env): Promise<Response> {
  const origin = request.headers.get("Origin");
  const headers = {
    "Content-Type": "application/json",
    ...corsHeaders(origin),
  };

  if (request.method === "OPTIONS") {
    return new Response(null, { status: 204, headers: corsHeaders(origin) });
  }

  if (origin && !resolveAllowedOrigin(origin)) {
    return new Response(JSON.stringify({ error: "Origin not allowed" }), {
      status: 403,
      headers,
    });
  }

  if (request.method !== "POST") {
    return new Response(JSON.stringify({ error: "Method not allowed" }), {
      status: 405,
      headers,
    });
  }

  if (!env.GEMINI_API_KEY) {
    return new Response(JSON.stringify({ error: "Server missing GEMINI_API_KEY" }), {
      status: 500,
      headers,
    });
  }

  const clientIp =
    request.headers.get("CF-Connecting-IP") ??
    request.headers.get("X-Forwarded-For") ??
    "local";

  if (isRateLimited(clientIp, Date.now())) {
    return new Response(JSON.stringify({ error: "Rate limit exceeded. Please try again shortly." }), {
      status: 429,
      headers,
    });
  }

  let payload: ChatRequestPayload;
  try {
    payload = (await request.json()) as ChatRequestPayload;
  } catch {
    return new Response(JSON.stringify({ error: "Invalid JSON payload" }), {
      status: 400,
      headers,
    });
  }

  const validMessages = (payload.messages ?? []).filter(
    (m) => (m.role === "user" || m.role === "model") && typeof m.text === "string" && m.text.trim().length > 0,
  );

  if (validMessages.length === 0) {
    return new Response(JSON.stringify({ error: "At least one message is required" }), {
      status: 400,
      headers,
    });
  }

  const trimmedSystem =
    typeof payload.systemInstruction === "string"
      ? payload.systemInstruction.trim().slice(0, MAX_SYSTEM_INSTRUCTION_CHARS)
      : "";

  const totalChars =
    validMessages.reduce((acc, m) => acc + m.text.length, 0) + trimmedSystem.length;
  if (totalChars > MAX_PROMPT_CHARS) {
    return new Response(JSON.stringify({ error: "Prompt exceeds maximum allowed length" }), {
      status: 400,
      headers,
    });
  }

  const model = env.GEMMA_MODEL || DEFAULT_MODEL;
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent`;

  const body: Record<string, unknown> = {
    contents: validMessages.map((m) => ({
      role: m.role,
      parts: [{ text: m.text }],
    })),
    generationConfig: {
      temperature: 0.7,
      maxOutputTokens: 1024,
      thinkingConfig: {
        thinkingLevel: "minimal",
      },
    },
  };

  if (trimmedSystem.length > 0) {
    body.systemInstruction = {
      parts: [{ text: trimmedSystem }],
    };
  }

  const upstream = await fetch(endpoint, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "x-goog-api-key": env.GEMINI_API_KEY,
    },
    body: JSON.stringify(body),
  });

  let data: GeminiResponse = {};
  try {
    data = (await upstream.json()) as GeminiResponse;
  } catch {
    return new Response(
      JSON.stringify({ error: `Upstream returned non-JSON response (${upstream.status})` }),
      { status: 502, headers },
    );
  }

  if (!upstream.ok) {
    return new Response(
      JSON.stringify({
        error: data.error?.message ?? `Upstream Gemini API error (${upstream.status})`,
      }),
      { status: upstream.status >= 500 ? 502 : upstream.status, headers },
    );
  }

  const parts = data.candidates?.[0]?.content?.parts ?? [];
  const replyText = parts
    .filter((p) => !p.thought && typeof p.text === "string")
    .map((p) => p.text)
    .join("")
    .trim();

  if (!replyText) {
    return new Response(JSON.stringify({ error: "Empty response from Gemma 4" }), {
      status: 502,
      headers,
    });
  }

  return new Response(JSON.stringify({ reply: replyText, model }), {
    status: 200,
    headers,
  });
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    if (url.pathname === "/api/chat") {
      return handleChatRequest(request, env);
    }
    if (env.ASSETS) {
      return env.ASSETS.fetch(request);
    }
    return new Response("Not Found", { status: 404 });
  },
};
