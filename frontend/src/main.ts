import "./style.css";
import { fetchSharedTranslation, requestTranslation } from "./api/translatorApi";
import type { Analysis, DetailLevel, Direction, SharedTranslationResponse, TranslateResponse, WordType } from "./types/api";
import { escapeHtml } from "./utils/escapeHtml";

const app = document.querySelector<HTMLDivElement>("#app");
if (!app) {
  throw new Error("アプリのマウント先が見つかりません。");
}

app.innerHTML = `
  <div id="cursor"></div>
  <div class="blob blob1"></div>
  <div class="blob blob2"></div>
  <div class="blob blob3"></div>

  <div class="wrap">
    <header>
      <div class="logo-group">
        <div class="logo-badge">YAKU-YO!</div>
        <div class="logo-sub">翻訳スタジオ</div>
      </div>
      <div class="header-sticker">
        <div class="dot"></div>
        AI Powered
      </div>
    </header>

    <div class="api-bar">
      <span>🔑</span>
      <label>OpenAI API Key</label>
      <input id="apiKey" type="password" placeholder="sk-... (未入力時はサーバー環境変数を使用)" autocomplete="off" />
      <select id="modelSelect" aria-label="モデル選択">
        <option value="gpt-4.1-nano" selected>コスト優先</option>
        <option value="gpt-4.1">高品質</option>
      </select>
      <select id="detailLevelSelect" aria-label="解説レベル選択">
        <option value="simple">簡単</option>
        <option value="standard" selected>標準</option>
        <option value="advanced">高度</option>
      </select>
    </div>

    <div class="dir-row">
      <div class="dir-pill">
        <button class="dir-btn active" id="btnJaEn">🇯🇵 日本語</button>
        <button class="dir-btn" id="btnEnJa">🇺🇸 English</button>
      </div>
      <button class="swap-btn" id="swapBtn" title="入れ替え">⇌</button>
      <div class="dir-label-badge" id="dirLabel">JP → EN</div>
    </div>

    <div class="cards-row">
      <div class="card">
        <div class="card-header pink-bg">
          <div class="card-title">✏️ 入力テキスト</div>
          <div class="lang-chip" id="srcLang">JA</div>
        </div>
        <div class="card-body">
          <textarea id="inputText" placeholder="ここに入力してください..."></textarea>
        </div>
        <div class="char-row">
          <div class="char-count"><span id="charCount">0</span> 文字</div>
        </div>
      </div>

      <div class="card">
        <div class="card-header cyan-bg">
          <div class="card-title">✨ 翻訳結果</div>
          <div class="lang-chip" id="tgtLang">EN</div>
        </div>
        <div class="card-body">
          <div class="output-body" id="outputText">
            <span class="placeholder-hint">翻訳がここに表示されます〜</span>
          </div>
        </div>
        <div class="char-row">
          <div class="char-count"></div>
          <div class="action-row">
            <button class="small-btn" id="copyBtn">コピー 📋</button>
            <button class="small-btn" id="shareBtn">共有 🔗</button>
          </div>
        </div>
      </div>
    </div>

    <button class="translate-btn" id="translateBtn">
      <span class="btn-emoji" id="btnEmoji">🚀</span>
      <span id="btnText">翻訳 ＆ 解析する</span>
    </button>
    <div class="hint">ショートカット: <kbd>Cmd</kbd> + <kbd>Enter</kbd></div>

    <div class="share-box" id="shareBox">
      <div class="share-label">共有URL</div>
      <div class="share-url" id="shareUrlText"></div>
      <button class="small-btn" id="shareCopyBtn">コピー</button>
    </div>

    <div class="error-toast" id="errorToast">
      <span>💥</span>
      <span id="errorMsg">エラーが発生しました</span>
    </div>

    <div class="analysis-wrap" id="analysisWrap">
      <div class="tabs-bar">
        <button class="tab-btn active" data-tab="grammar">📖 文法解説</button>
        <button class="tab-btn" data-tab="structure">🎨 文の構造</button>
        <button class="tab-btn" data-tab="notes">💡 補足メモ</button>
      </div>
      <div class="tab-pane show" id="tab-grammar"></div>
      <div class="tab-pane" id="tab-structure"></div>
      <div class="tab-pane" id="tab-notes"></div>
    </div>

    <footer>Made with ❤️ · Powered by OpenAI</footer>
  </div>
`;

const state = {
  direction: "ja-en" as Direction,
  translationText: "",
  shareUrl: ""
};

const elements = {
  cursor: getElement<HTMLDivElement>("cursor"),
  apiKey: getElement<HTMLInputElement>("apiKey"),
  modelSelect: getElement<HTMLSelectElement>("modelSelect"),
  detailLevelSelect: getElement<HTMLSelectElement>("detailLevelSelect"),
  btnJaEn: getElement<HTMLButtonElement>("btnJaEn"),
  btnEnJa: getElement<HTMLButtonElement>("btnEnJa"),
  swapBtn: getElement<HTMLButtonElement>("swapBtn"),
  dirLabel: getElement<HTMLDivElement>("dirLabel"),
  srcLang: getElement<HTMLDivElement>("srcLang"),
  tgtLang: getElement<HTMLDivElement>("tgtLang"),
  inputText: getElement<HTMLTextAreaElement>("inputText"),
  outputText: getElement<HTMLDivElement>("outputText"),
  charCount: getElement<HTMLSpanElement>("charCount"),
  copyBtn: getElement<HTMLButtonElement>("copyBtn"),
  shareBtn: getElement<HTMLButtonElement>("shareBtn"),
  translateBtn: getElement<HTMLButtonElement>("translateBtn"),
  btnEmoji: getElement<HTMLSpanElement>("btnEmoji"),
  btnText: getElement<HTMLSpanElement>("btnText"),
  shareBox: getElement<HTMLDivElement>("shareBox"),
  shareUrlText: getElement<HTMLDivElement>("shareUrlText"),
  shareCopyBtn: getElement<HTMLButtonElement>("shareCopyBtn"),
  errorToast: getElement<HTMLDivElement>("errorToast"),
  errorMsg: getElement<HTMLSpanElement>("errorMsg"),
  analysisWrap: getElement<HTMLDivElement>("analysisWrap"),
  tabGrammar: getElement<HTMLDivElement>("tab-grammar"),
  tabStructure: getElement<HTMLDivElement>("tab-structure"),
  tabNotes: getElement<HTMLDivElement>("tab-notes")
};

setupCursor();
setupTabSwitcher();
setupActions();
updateDirection("ja-en");
void loadSharedResultIfRequested();

function getElement<T extends HTMLElement>(id: string): T {
  const element = document.getElementById(id);
  if (!element) {
    throw new Error(`必要な要素が見つかりません: ${id}`);
  }
  return element as T;
}

function setupCursor(): void {
  const hoverTargets = "button, input, textarea, a";
  document.addEventListener("mousemove", (event) => {
    elements.cursor.style.left = `${event.clientX}px`;
    elements.cursor.style.top = `${event.clientY}px`;
  });

  document.querySelectorAll<HTMLElement>(hoverTargets).forEach((node) => {
    node.addEventListener("mouseenter", () => elements.cursor.classList.add("big"));
    node.addEventListener("mouseleave", () => elements.cursor.classList.remove("big"));
  });
}

function setupTabSwitcher(): void {
  document.querySelectorAll<HTMLButtonElement>(".tab-btn").forEach((button) => {
    button.addEventListener("click", () => {
      const tabName = button.dataset.tab;
      if (!tabName) {
        return;
      }

      document.querySelectorAll<HTMLButtonElement>(".tab-btn").forEach((item) => item.classList.remove("active"));
      document.querySelectorAll<HTMLDivElement>(".tab-pane").forEach((pane) => pane.classList.remove("show"));
      button.classList.add("active");
      getElement<HTMLDivElement>(`tab-${tabName}`).classList.add("show");
    });
  });
}

function setupActions(): void {
  elements.btnJaEn.addEventListener("click", () => updateDirection("ja-en"));
  elements.btnEnJa.addEventListener("click", () => updateDirection("en-ja"));
  elements.swapBtn.addEventListener("click", swapDirection);
  elements.inputText.addEventListener("input", updateCharacterCount);
  elements.translateBtn.addEventListener("click", () => void translate());
  elements.copyBtn.addEventListener("click", () => void copyTranslation());
  elements.shareBtn.addEventListener("click", () => void copyShareUrl());
  elements.shareCopyBtn.addEventListener("click", () => void copyShareUrl(true));

  document.addEventListener("keydown", (event) => {
    if ((event.metaKey || event.ctrlKey) && event.key === "Enter") {
      void translate();
    }
  });
}

function updateDirection(direction: Direction): void {
  state.direction = direction;
  elements.btnJaEn.classList.toggle("active", direction === "ja-en");
  elements.btnEnJa.classList.toggle("active", direction === "en-ja");
  elements.srcLang.textContent = direction === "ja-en" ? "JA" : "EN";
  elements.tgtLang.textContent = direction === "ja-en" ? "EN" : "JA";
  elements.dirLabel.textContent = direction === "ja-en" ? "JP → EN" : "EN → JP";
  elements.inputText.placeholder = direction === "ja-en" ? "ここに入力してください..." : "Enter text here...";
}

function swapDirection(): void {
  elements.swapBtn.classList.add("spin");
  setTimeout(() => elements.swapBtn.classList.remove("spin"), 400);

  const nextDirection: Direction = state.direction === "ja-en" ? "en-ja" : "ja-en";
  if (state.translationText) {
    elements.inputText.value = state.translationText;
    updateCharacterCount();
  }

  updateDirection(nextDirection);
  clearResultArea();
}

function updateCharacterCount(): void {
  elements.charCount.textContent = String(elements.inputText.value.length);
}

function clearResultArea(): void {
  state.translationText = "";
  state.shareUrl = "";
  elements.outputText.innerHTML = `<span class="placeholder-hint">翻訳がここに表示されます〜</span>`;
  elements.analysisWrap.classList.remove("show");
  elements.shareBox.classList.remove("show");
}

function showError(message: string): void {
  elements.errorMsg.textContent = message;
  elements.errorToast.classList.add("show");
}

function hideError(): void {
  elements.errorToast.classList.remove("show");
}

function setLoading(isLoading: boolean): void {
  elements.translateBtn.classList.toggle("loading", isLoading);
  elements.btnText.textContent = isLoading ? "翻訳中..." : "翻訳 ＆ 解析する";
  elements.btnEmoji.textContent = isLoading ? "⏳" : "🚀";
}

async function translate(): Promise<void> {
  const text = elements.inputText.value.trim();
  if (!text) {
    showError("翻訳するテキストを入力してください。");
    return;
  }

  hideError();
  if (!elements.apiKey.value.trim()) {
    showError("APIキーが未入力です。未入力時はサーバー側の OPENAI_API_KEY が必要です。");
  }
  setLoading(true);
  // 翻訳中は前回結果を消して、ユーザーへ処理中メッセージを見せる。
  clearResultArea();
  elements.outputText.innerHTML = `<span class="placeholder-hint">解析中です...</span>`;

  try {
    const response = await requestTranslation({
      text,
      direction: state.direction,
      apiKey: elements.apiKey.value.trim() || undefined,
      model: elements.modelSelect.value,
      detailLevel: elements.detailLevelSelect.value as DetailLevel
    });
    renderTranslatedResult(response);
  } catch (error) {
    const message = error instanceof Error ? error.message : "翻訳に失敗しました。";
    showError(`エラー: ${message}`);
    elements.outputText.innerHTML = `<span class="placeholder-hint">エラーが発生しました 💥</span>`;
  } finally {
    setLoading(false);
  }
}

function renderTranslatedResult(response: TranslateResponse): void {
  const normalizedShareUrl = response.shareUrl.startsWith("/")
    ? `${window.location.origin}${response.shareUrl}`
    : response.shareUrl;

  state.translationText = response.translation;
  state.shareUrl = normalizedShareUrl;
  elements.outputText.textContent = response.translation;
  elements.shareUrlText.textContent = normalizedShareUrl;
  elements.shareBox.classList.add("show");
  renderAnalysis(response.analysis);
}

function renderAnalysis(analysis: Analysis): void {
  renderGrammar(analysis.grammar);
  renderStructure(
    analysis.words,
    analysis.syntax,
    analysis.sentencePattern,
    analysis.sentenceSlots,
    analysis.idioms,
    analysis.sourceSentence
  );
  renderNotes(analysis.notes);
  elements.analysisWrap.classList.add("show");
}

function renderGrammar(grammar: Analysis["grammar"]): void {
  if (grammar.length === 0) {
    elements.tabGrammar.innerHTML = `<p class="placeholder-hint">情報なし</p>`;
    return;
  }

  const colors = ["g-pink", "g-cyan", "g-lime", "g-coral", "g-purple"];
  const rows = grammar
    .map((item, index) => {
      return `
        <tr>
          <td class="${colors[index % colors.length]}">${escapeHtml(item.label)}</td>
          <td style="font-family:'Noto Sans JP',sans-serif;">${escapeHtml(item.value)}</td>
        </tr>
      `;
    })
    .join("");

  elements.tabGrammar.innerHTML = `<table class="grammar-table">${rows}</table>`;
}

function renderStructure(
  words: Analysis["words"],
  syntax: string,
  sentencePattern: string,
  sentenceSlots: string,
  idioms: Analysis["idioms"],
  sourceText: string
): void {
  if (words.length === 0) {
    elements.tabStructure.innerHTML = `<p class="placeholder-hint">情報なし</p>`;
    return;
  }

  const typeClass: Record<WordType, string> = {
    noun: "wt-noun",
    verb: "wt-verb",
    adj: "wt-adj",
    prep: "wt-prep",
    adv: "wt-adv",
    particle: "wt-particle",
    other: "wt-other"
  };

  const tagClass: Record<WordType, string> = {
    noun: "wt-tag-noun",
    verb: "wt-tag-verb",
    adj: "wt-tag-adj",
    prep: "wt-tag-prep",
    adv: "wt-tag-adv",
    particle: "wt-tag-particle",
    other: "wt-tag-other"
  };

  const typeLabel: Record<WordType, string> = {
    noun: "名詞",
    verb: "動詞",
    adj: "形容詞",
    prep: "前置詞",
    adv: "副詞",
    particle: "助詞",
    other: "その他"
  };

  const sentenceHtml = words
    .map((word) => `<span class="wtoken ${typeClass[word.type]}">${escapeHtml(word.word)}</span>`)
    .join(" ");

  const listHtml = words
    .map((word) => {
      const reading = word.reading ? `<span class="word-reading">(${escapeHtml(word.reading)})</span>` : "";
      return `
        <div class="word-row">
          <span class="word-tag ${tagClass[word.type]}">${typeLabel[word.type]}</span>
          <span class="word-form">${escapeHtml(word.word)}</span>
          ${reading}
          <span class="word-meaning">${escapeHtml(word.meaning)}</span>
        </div>
      `;
    })
    .join("");

  const safeSyntax = (syntax ?? "").trim();
  const safePattern = (sentencePattern ?? "").trim();
  const safeSlots = (sentenceSlots ?? "").trim();
  const safeSource = (sourceText ?? "").trim();
  const syntaxText = safeSyntax || "構文解説は生成されませんでした。";
  const patternText = safePattern || "文型情報なし";
  const slotsText = safeSlots || "SVOC情報なし";
  const sourceLine = safeSource || "原文情報なし";
  const idiomsHtml =
    (idioms ?? []).length > 0
      ? (idioms ?? []).map((idiom) => `<div class="legend-chip idiom-chip">🧠 ${escapeHtml(idiom)}</div>`).join("")
      : `<div class="legend-chip idiom-chip">🧠 熟語・定型表現なし</div>`;
  elements.tabStructure.innerHTML = `
    <div class="legend-row">
      <div class="legend-chip pattern-chip">文型: ${escapeHtml(patternText)}</div>
    </div>
    <div class="legend-row">
      <div class="legend-chip slot-chip">詳細: ${escapeHtml(slotsText)}</div>
    </div>
    <div class="notes-heading">📝 原文</div>
    <div class="notes-body" style="margin-bottom:14px;"><p>${escapeHtml(sourceLine)}</p></div>
    <div class="legend-row">${idiomsHtml}</div>
    <div class="notes-heading">🧩 文全体の構造</div>
    <div class="notes-body"><p>${escapeHtml(analysisSyntaxSummary(words))}</p></div>
    <div class="notes-body" style="margin-bottom:14px;"><p>${escapeHtml(syntaxText)}</p></div>
    <div class="legend-row">
      <div class="legend-chip" style="background:#cce8ff;">🔵 名詞</div>
      <div class="legend-chip" style="background:#ccf0d4;">🟢 動詞</div>
      <div class="legend-chip" style="background:#ffd0e8;">🩷 形容詞</div>
      <div class="legend-chip" style="background:#ffe4c4;">🟠 前置詞</div>
      <div class="legend-chip" style="background:#efe6ff;">🟣 副詞</div>
      <div class="legend-chip" style="background:var(--yellow);">🟡 助詞</div>
      <div class="legend-chip" style="background:rgba(26,26,46,0.08);">⚪️ その他</div>
    </div>
    <div class="structure-sent">${sentenceHtml}</div>
    <div class="word-list">${listHtml}</div>
  `;
}

function renderNotes(notes: string): void {
  if (!notes.trim()) {
    elements.tabNotes.innerHTML = `<p class="placeholder-hint">情報なし</p>`;
    return;
  }

  const paragraphs = notes
    .split("\n")
    .filter((line) => line.trim().length > 0)
    .map((line) => `<p>${escapeHtml(line)}</p>`)
    .join("");

  elements.tabNotes.innerHTML = `
    <div class="notes-heading">💬 翻訳メモ ＆ ニュアンス</div>
    <div class="notes-body">${paragraphs}</div>
  `;
}

function analysisSyntaxSummary(words: Analysis["words"]): string {
  const tokenCount = words.length;
  if (tokenCount === 0) {
    return "構文情報はありません。";
  }
  return `主要語句 ${tokenCount} 件を抽出し、主節・修飾関係の把握を優先して表示しています。`;
}

async function copyTranslation(): Promise<void> {
  if (!state.translationText) {
    showError("コピー対象の翻訳結果がありません。");
    return;
  }

  await navigator.clipboard.writeText(state.translationText);
  animateCopied(elements.copyBtn, "✅ コピー完了");
}

async function copyShareUrl(fromShareBox = false): Promise<void> {
  if (!state.shareUrl) {
    showError("共有URLがまだ作成されていません。");
    return;
  }
  await navigator.clipboard.writeText(state.shareUrl);
  animateCopied(fromShareBox ? elements.shareCopyBtn : elements.shareBtn, "✅ コピー完了");
}

function animateCopied(target: HTMLButtonElement, copiedLabel: string): void {
  const original = target.textContent ?? "";
  target.textContent = copiedLabel;
  target.classList.add("ok");
  setTimeout(() => {
    target.textContent = original;
    target.classList.remove("ok");
  }, 1600);
}

async function loadSharedResultIfRequested(): Promise<void> {
  const query = new URLSearchParams(window.location.search);
  const shareId = query.get("share");
  if (!shareId) {
    return;
  }

  setLoading(true);
  hideError();
  try {
    const shared = await fetchSharedTranslation(shareId);
    applySharedResult(shared);
  } catch (error) {
    const message = error instanceof Error ? error.message : "共有データの読み込みに失敗しました。";
    showError(`共有読み込みエラー: ${message}`);
  } finally {
    setLoading(false);
  }
}

function applySharedResult(shared: SharedTranslationResponse): void {
  // 共有URLで開いた時に、元の翻訳状態をUIへ反映する。
  updateDirection(shared.direction);
  elements.inputText.value = shared.inputText;
  updateCharacterCount();

  const shareUrl = `${window.location.origin}${window.location.pathname}?share=${encodeURIComponent(shared.shareId)}`;
  renderTranslatedResult({
    ...shared,
    shareUrl
  });
}
