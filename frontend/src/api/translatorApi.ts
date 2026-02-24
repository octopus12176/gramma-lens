import type {
  ApiErrorResponse,
  SharedTranslationResponse,
  TranslateRequest,
  TranslateResponse
} from "../types/api";

async function parseError(response: Response): Promise<string> {
  try {
    const payload = (await response.json()) as ApiErrorResponse;
    return payload.message ?? `HTTP ${response.status}`;
  } catch {
    return `HTTP ${response.status}`;
  }
}

export async function requestTranslation(request: TranslateRequest): Promise<TranslateResponse> {
  const response = await fetch("/api/translate", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(request)
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }

  return (await response.json()) as TranslateResponse;
}

export async function fetchSharedTranslation(shareId: string): Promise<SharedTranslationResponse> {
  const response = await fetch(`/api/share/${encodeURIComponent(shareId)}`);
  if (!response.ok) {
    throw new Error(await parseError(response));
  }
  return (await response.json()) as SharedTranslationResponse;
}
