import { obtenerTokenValido } from "../auth/tokenStore";

const BASE_URL = "http://localhost:8080";

export type ApiMessageLevel = "SUCCESS" | "ERROR" | "FATAL" | "WARNING" | "INFO";

export interface ApiMessage {
  level: ApiMessageLevel;
  content: string;
}

export interface ApiResponse<T> {
  data: T[];
  messageList: ApiMessage[];
  token: string;
}

export class ApiError extends Error {
  readonly status: number;
  readonly messages: ApiMessage[];

  constructor(status: number, messages: ApiMessage[]) {
    super(messages.map((m) => m.content).join(" ") || "Ocurrió un error inesperado");
    this.status = status;
    this.messages = messages;
  }
}

async function request<T>(method: string, path: string, body?: unknown): Promise<ApiResponse<T>> {
  const token = await obtenerTokenValido();

  const response = await fetch(`${BASE_URL}${path}`, {
    method,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  let parsed: ApiResponse<T>;
  try {
    parsed = (await response.json()) as ApiResponse<T>;
  } catch {
    parsed = { data: [], messageList: [], token: "" };
  }

  if (!response.ok) {
    throw new ApiError(response.status, parsed.messageList ?? []);
  }

  return parsed;
}

export const apiClient = {
  get: <T>(path: string) => request<T>("GET", path),
  post: <T>(path: string, body?: unknown) => request<T>("POST", path, body),
  put: <T>(path: string, body?: unknown) => request<T>("PUT", path, body),
  patch: <T>(path: string, body?: unknown) => request<T>("PATCH", path, body),
};

export function firstMessage(response: ApiResponse<unknown>): string {
  return response.messageList[0]?.content ?? "Listo";
}
