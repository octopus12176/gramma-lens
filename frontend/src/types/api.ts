export type Direction = "ja-en" | "en-ja";
export type DetailLevel = "simple" | "standard" | "advanced";

export interface TranslateRequest {
  text: string;
  direction: Direction;
  apiKey?: string;
  model?: string;
  detailLevel?: DetailLevel;
}

export interface GrammarPoint {
  label: string;
  value: string;
}

export type WordType = "noun" | "verb" | "adj" | "prep" | "adv" | "particle" | "other";

export interface WordToken {
  word: string;
  reading?: string | null;
  type: WordType;
  meaning: string;
}

export interface Analysis {
  grammar: GrammarPoint[];
  words: WordToken[];
  idioms: string[];
  sourceSentence: string;
  sentencePattern: string;
  sentenceSlots: string;
  syntax: string;
  notes: string;
}

export interface TranslateResponse {
  translation: string;
  analysis: Analysis;
  inputText: string;
  direction: Direction;
  shareId: string;
  shareUrl: string;
  createdAt: string;
}

export interface SharedTranslationResponse {
  translation: string;
  analysis: Analysis;
  inputText: string;
  direction: Direction;
  shareId: string;
  createdAt: string;
}

export interface ApiErrorResponse {
  message: string;
}
