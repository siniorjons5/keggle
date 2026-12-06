package com.example.data

enum class GeneratorCategory(val title: String) {
    TEXT("کار با متن و پرامپت"),
    IMAGE("کار با عکس (تولید و ویرایش)"),
    VIDEO("تولید ویدئو")
}

data class AiModelSpec(
    val id: String,
    val name: String,
    val repoId: String,
    val kaggleSlug: String,
    val isCpuOnly: Boolean = false,
    val category: GeneratorCategory,
    val paramsBillion: String,
    val sizeInfo: String,
    val bestFor: String,
    val strengths: String,
    val usageNotes: String,
    val pipelineKey: String
)

object KaggleServerTemplate {

    val ALL_MODELS: List<AiModelSpec> = listOf(
        // ==================== بخش ۱A: چت ساده و ترجمه پرامپت (CPU رایگان) ====================
        AiModelSpec(
            id = "gemma4_e4b_abliterated_cpu",
            name = "CPU | Gemma 4 E4B Abliterated",
            repoId = "mradermacher/Huihui-gemma-4-E4B-it-abliterated-GGUF",
            kaggleSlug = "gemma4-e4b-abliterated-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۴.۵ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~3.5 GB | سرعت بالا در دانلود و اجرا",
            bestFor = "چت روزمره بدون سانسور، پاسخ‌گویی سریع و ترجمه پرامپت بدون مصرف GPU",
            strengths = "موجود در Hugging Face و Private Models کگل",
            usageNotes = "سهمیه ۳۰ ساعته GPU را مصرف نمی‌کند.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "qwen3_8b_cpu",
            name = "CPU | Qwen3-8B Abliterated",
            repoId = "mradermacher/Huihui-Qwen3-8B-abliterated-v2-GGUF",
            kaggleSlug = "qwen3-8b-abliterated-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~5.0 GB | فارسی بسیار روان",
            bestFor = "چت فارسی روان، جستجوی وب و پرامپت‌نویسی بدون روشن کردن گرافیک",
            strengths = "درک عالی زبان محاوره‌ای فارسی",
            usageNotes = "مناسب مکالمات طولانی بدون مصرف سهمیه گرافیک.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "gemma4_e4b_cpu",
            name = "CPU | Gemma 4 E4B Instruct",
            repoId = "bartowski/google_gemma-4-E4B-it-GGUF",
            kaggleSlug = "gemma4-e4b-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۴.۵ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~3.5 GB | نسخه استاندارد گوگل",
            bestFor = "پاسخ‌های منظم، دسته‌بندی متن و کارهای عمومی بدون گرافیک",
            strengths = "نسخه رسمی گوگل با پایداری بالا",
            usageNotes = "بدون نیاز به GPU.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "llama31_8b_cpu",
            name = "CPU | Llama-3.1-8B Uncensored",
            repoId = "Orenguteng/Llama-3.1-8B-Lexi-Uncensored-V2-GGUF",
            kaggleSlug = "llama31-8b-uncensored-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~4.9 GB | بدون محدودیت",
            bestFor = "نویسندگی خلاقانه و مکالمه آزاد روی CPU رایگان",
            strengths = "بدون سانسور",
            usageNotes = "بدون مصرف سهمیه GPU.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "qwen25_3b_cpu",
            name = "CPU | Qwen2.5-3B Ultra Fast",
            repoId = "Qwen/Qwen2.5-3B-Instruct-GGUF",
            kaggleSlug = "qwen25-3b-cpu-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۳ میلیاردی GGUF (فوق‌سریع)",
            sizeInfo = "حجم ~2.1 GB | سریع‌ترین استارت",
            bestFor = "سریع‌ترین پاسخ‌گویی متنی روی CPU کگل",
            strengths = "سبک‌ترین و سریع‌ترین مدل متنی",
            usageNotes = "ایده‌آل برای ترجمه آنی پرامپت‌های عکس و ویدئو.",
            pipelineKey = "llm_gguf_cpu"
        ),

        // ==================== بخش ۱B: کدینگ و استدلال سنگین (GPU T4 x2) ====================
        AiModelSpec(
            id = "qwen35_27b",
            name = "GPU | Qwen3.5-27B Abliterated",
            repoId = "huihui-ai/Huihui-Qwen3.5-27B-abliterated",
            kaggleSlug = "qwen35-27b-abliterated",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۷ میلیاردی (GPU T4 x2)",
            sizeInfo = "مصرف ۱۷ گیگ VRAM (حالت 4-bit)",
            bestFor = "برنامه‌نویسی پیچیده، معماری نرم‌افزار و پرامپت‌نویسی سینمایی",
            strengths = "نسل جدید Qwen 3.5 بدون سانسور با قدرت هر دو کارت گرافیک T4",
            usageNotes = "حتماً شتاب‌دهنده کگل را روی GPU T4 x2 بگذارید.",
            pipelineKey = "llm_qwen35_27b"
        ),
        AiModelSpec(
            id = "mistral_nemo_heretic_12b",
            name = "GPU | Mistral-Nemo 12B Heretic",
            repoId = "DavidAU/Mistral-Nemo-2407-12B-Thinking-Claude-Gemini-GPT5.2-Uncensored-HERETIC",
            kaggleSlug = "mistral-nemo-12b-heretic",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۱۲.۲ میلیاردی (GPU T4 x2)",
            sizeInfo = "مصرف ۸ گیگ VRAM (حالت 4-bit)",
            bestFor = "کدنویسی سریع، داستان‌پردازی بی‌پرده و استدلال",
            strengths = "سرعت بالا روی GPU همراه با قدرت استدلال ترکیبی",
            usageNotes = "اجرا روی GPU T4 x2.",
            pipelineKey = "llm_heretic_12b"
        ),

        // ==================== بخش ۲: کار با عکس (GPU T4 x2) ====================
        AiModelSpec(
            id = "playground_v25_new",
            name = "Playground v2.5 Aesthetic",
            repoId = "playgroundai/playground-v2.5-1024px-aesthetic",
            kaggleSlug = "playground-v25-aesthetic",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "مدل زیبایی‌شناختی (SDXL)",
            sizeInfo = "حجم ~6.9 GB | اجرای سریع روی cuda:0",
            bestFor = "چهره‌های جذاب استودیویی و نورپردازی نرم در زمان کوتاه",
            strengths = "کیفیت رنگ و نور استودیویی",
            usageNotes = "Steps: 25-30 و CFG: 3.0.",
            pipelineKey = "playground_v25_new"
        ),
        AiModelSpec(
            id = "sdxl_lightning_new",
            name = "SDXL-Lightning 4-Step",
            repoId = "ByteDance/SDXL-Lightning",
            kaggleSlug = "sdxl-lightning-4step",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "نسخه ۴ مرحله‌ای (SDXL)",
            sizeInfo = "حجم ~12 GB | رندر زیر ۱۰ ثانیه",
            bestFor = "تولید آنی تصویر در فقط ۴ مرحله",
            strengths = "سریع‌ترین موتور تولید عکس",
            usageNotes = "Steps را روی 4 و CFG را روی 0.0 بگذارید.",
            pipelineKey = "sdxl_lightning_new"
        ),
        AiModelSpec(
            id = "omnigen_edit_new",
            name = "OmniGen v1 Edit",
            repoId = "Shitao/OmniGen-v1-diffusers",
            kaggleSlug = "omnigen-v1-edit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "موتور یکپارچه ویرایش دستوری",
            sizeInfo = "حجم ~15.5 GB | bfloat16 + Offload",
            bestFor = "تغییر رنگ لباس، استایل و محیط با دستور متنی و حفظ چهره",
            strengths = "بدون سانسور و بدون نیاز به ماسک",
            usageNotes = "در تب «ویرایش» عکس مرجع را بدهید.",
            pipelineKey = "omnigen_edit_new"
        ),
        AiModelSpec(
            id = "kolors_new",
            name = "Kwai-Kolors FP16",
            repoId = "Kwai-Kolors/Kolors-diffusers",
            kaggleSlug = "kwai-kolors-fp16",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "مدل استودیویی (ChatGLM)",
            sizeInfo = "حجم ~18 GB | اجرای fp16 + Offload",
            bestFor = "اجرای دقیق پرامپت‌های طولانی و پرتره استودیویی",
            strengths = "انکودر متنی ChatGLM بدون محدودیت ۷۷ توکن",
            usageNotes = "Steps: 25 و CFG: 5.0.",
            pipelineKey = "kolors_new"
        ),
        AiModelSpec(
            id = "flux1_dev_full",
            name = "FLUX.1 [dev] NF4",
            repoId = "diffusers/FLUX.1-dev-bnb-4bit",
            kaggleSlug = "flux1-dev-nf4",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی مرجع (12B NF4)",
            sizeInfo = "توزیع روی T4 x2",
            bestFor = "عکس‌های فوق‌واقع‌گرایانه و بافت طبیعی پوست",
            strengths = "کیفیت مرجع FLUX.1 dev",
            usageNotes = "Steps: 20-28 و CFG: 3.5.",
            pipelineKey = "flux1_dev_full"
        ),

        // ==================== بخش ۳: تولید ویدئو (GPU T4 x2) ====================
        AiModelSpec(
            id = "ltx_video_2b",
            name = "LTX-Video 2B",
            repoId = "Lightricks/LTX-Video",
            kaggleSlug = "ltx-video-2b",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۲ میلیاردی فوق‌سریع (2B)",
            sizeInfo = "حجم ~7.8 GB | سرعت رندر بالا",
            bestFor = "تولید سریع ویدئوهای روان از متن یا عکس",
            strengths = "پشتیبانی از متن به ویدئو و عکس به ویدئو",
            usageNotes = "اجرا روی GPU T4 x2.",
            pipelineKey = "ltx_video_2b"
        ),
        AiModelSpec(
            id = "wan_t2v_1_3b",
            name = "Wan 2.1 T2V 1.3B",
            repoId = "Wan-AI/Wan2.1-T2V-1.3B-Diffusers",
            kaggleSlug = "wan21-1-3b-diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱.۳ میلیاردی (1.3B)",
            sizeInfo = "حجم ~8.2 GB | مصرف ~۱۰ گیگ VRAM",
            bestFor = "ساخت ویدئو از متن با فیزیک طبیعی و حجم سبک",
            strengths = "مخصوص کارت‌های ۱۶ گیگابایتی مثل T4",
            usageNotes = "مدت ۳ تا ۵ ثانیه توصیه می‌شود.",
            pipelineKey = "wan_t2v"
        ),
        AiModelSpec(
            id = "cogvideox_15_i2v",
            name = "CogVideoX1.5-5B I2V",
            repoId = "THUDM/CogVideoX1.5-5B-I2V",
            kaggleSlug = "cogvideox-15-5b-i2v",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۵ میلیاردی نسل ۱.۵ (5B)",
            sizeInfo = "بهینه‌سازی Sequential Offload",
            bestFor = "تبدیل عکس به ویدئو با حفظ بالای جزئیات",
            strengths = "کیفیت رنگ و حرکت پایدار",
            usageNotes = "در تب «عکس به ویدئو» فریم شروع را انتخاب کنید.",
            pipelineKey = "cogvideox_15_i2v"
        )
    )

    private fun buildCopyCardSnippet(modelName: String, computeMode: String): String {
        val safeTitle = modelName.replace("\"", "'")
        return """
from IPython.display import display, HTML
display(HTML(f'''
<div dir="rtl" style="background:#0f172a;border:2px solid #10b981;border-radius:14px;padding:16px;margin:12px 0;font-family:Tahoma,sans-serif;color:#f8fafc;">
    <div style="font-size:15px;font-weight:bold;color:#34d399;margin-bottom:8px;">
        🚀 سرور $safeTitle ($computeMode) آماده اتصال است!
    </div>
    <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;background:#1e293b;padding:10px;border-radius:10px;border:1px solid #334155;">
        <input id="cf_tunnel_url" type="text" value="{tunnel_url}" readonly
               style="flex:1;min-width:220px;background:transparent;border:none;color:#38bdf8;font-family:monospace;font-size:13px;direction:ltr;outline:none;">
        <button id="copy_cf_btn"
                onclick="
                    var inp = document.getElementById('cf_tunnel_url');
                    inp.select();
                    inp.setSelectionRange(0, 99999);
                    if (navigator.clipboard) {{ navigator.clipboard.writeText(inp.value); }}
                    else {{ document.execCommand('copy'); }}
                    this.innerText = '✅ کپی شد!';
                    this.style.background = '#059669';
                "
                style="background:#0284c7;color:#fff;border:none;border-radius:8px;padding:10px 18px;font-size:13px;font-weight:bold;cursor:pointer;">
            📋 کپی آدرس سرور
        </button>
    </div>
</div>
'''))
""".trimIndent()
    }

    fun buildPythonScript(
        selectedModel: AiModelSpec,
        useGpu: Boolean = !selectedModel.isCpuOnly,
        loadSource: ModelLoadSource = ModelLoadSource.HUGGINGFACE_DOWNLOAD,
        customHfRepo: String = ""
    ): String {
        val effectiveRepoId = customHfRepo.trim().ifBlank { selectedModel.repoId }
        val effectiveDisplayName = if (customHfRepo.trim().isNotBlank()) {
            customHfRepo.trim().substringAfterLast("/")
        } else {
            selectedModel.name
        }
        val kaggleHandle = "hamedvhb/${selectedModel.kaggleSlug}/pytorch/default/1"
        val isTextOnly = selectedModel.category == GeneratorCategory.TEXT
        val isCpuGguf = selectedModel.pipelineKey == "llm_gguf_cpu"
        val computeLabel = if (useGpu) "GPU" else "CPU"
        val copyUiSnippet = buildCopyCardSnippet(effectiveDisplayName, computeLabel)

        val memoryExtractHelper = """
def parse_extracted_memory(raw_output: str, fallback_text: str) -> dict:
    cleaned = re.sub(r"```json\s*|```", "", raw_output).strip()
    m = re.search(r"\{.*\}", cleaned, flags=re.DOTALL)
    if m:
        try:
            data = json.loads(m.group(0))
            cat = str(data.get("category", "rules")).strip().lower()
            if cat not in ("personal", "skills", "rules", "projects"):
                cat = "rules"
            fact = str(data.get("edited_fact", fallback_text)).strip()
            return {"category": cat, "edited_fact": fact or fallback_text}
        except Exception:
            pass
    return {"category": "rules", "edited_fact": fallback_text}
""".trimIndent()

        if (isCpuGguf) {
            val ggufResolveBlock = if (loadSource == ModelLoadSource.HUGGINGFACE_DOWNLOAD) {
                """
from huggingface_hub import HfApi, hf_hub_download
HF_REPO = "$effectiveRepoId"
print(f"⬇️ در حال جستجو و دانلود سریع GGUF از Hugging Face: {HF_REPO}...")
api = HfApi()
repo_files = api.list_repo_files(HF_REPO)
gguf_candidates = [f for f in repo_files if f.lower().endswith(".gguf")]
if not gguf_candidates:
    raise FileNotFoundError(f"❌ هیچ فایل .gguf در مخزن {HF_REPO} پیدا نشد.")
preferred = [f for f in gguf_candidates if any(q in f.upper() for q in ["Q4_K_M", "Q4_K_S", "Q5_K_M", "Q4_0"])]
target_filename = preferred[0] if preferred else gguf_candidates[0]
print(f"📦 در حال دانلود فایل: {target_filename}")
GGUF_FILE_PATH = hf_hub_download(repo_id=HF_REPO, filename=target_filename, local_dir="/kaggle/working/hf_models")
""".trimIndent()
            } else {
                """
import kagglehub
search_roots = ["/kaggle/input"]
try:
    mounted_dir = kagglehub.model_download("$kaggleHandle")
    if mounted_dir:
        search_roots.insert(0, mounted_dir)
except Exception as e:
    print(f"⚠️ تلاش از مسیر /kaggle/input ({e})")

gguf_files = []
for sp in search_roots:
    for root, dirs, files in os.walk(sp, followlinks=True):
        for f in files:
            if f.lower().endswith(".gguf"):
                gguf_files.append(os.path.join(root, f))

if not gguf_files:
    raise FileNotFoundError("❌ هیچ فایل .gguf پیدا نشد! مدل را در Input اضافه کنید یا حالت دانلود مستقیم را بزنید.")
GGUF_FILE_PATH = gguf_files[0]
""".trimIndent()
            }

            val llamaInstallCmd = if (useGpu) {
                """subprocess.run([sys.executable, "-m", "pip", "install", "-q", "llama-cpp-python"], check=False)"""
            } else {
                """
subprocess.run([
    sys.executable, "-m", "pip", "install", "-q",
    "llama-cpp-python",
    "--extra-index-url", "https://abetlen.github.io/llama-cpp-python/whl/cpu"
], check=False)
""".trimIndent()
            }

            return """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - Kaggle GGUF Server
# مدل: $effectiveDisplayName ($computeLabel)
# ============================================================
import os, sys, time, threading, subprocess, re, json
from typing import Optional, List

$llamaInstallCmd
subprocess.run([sys.executable, "-m", "pip", "install", "-q", "fastapi", "uvicorn", "duckduckgo-search", "huggingface_hub", "kagglehub"], check=False)
subprocess.run(["wget", "-q", "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64", "-O", "cloudflared"], check=False)
subprocess.run(["chmod", "+x", "cloudflared"], check=False)

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from llama_cpp import Llama
import uvicorn

$ggufResolveBlock
print(f"⚡ بارگذاری مدل متنی از مسیر: {GGUF_FILE_PATH}")

llm = Llama(
    model_path=GGUF_FILE_PATH,
    n_ctx=4096,
    n_threads=os.cpu_count() or 4,
    n_gpu_layers=${if (useGpu) "-1" else "0"},
    verbose=False
)
print("✅ سرور متنی آماده است!")

def generate_llm(system_prompt: str, user_prompt: str, max_tokens: int = 750, disable_thinking: bool = False, history: list = None, temperature: float = 0.7, top_p: float = 0.9) -> str:
    final_user = ("/no_think\n" + user_prompt) if disable_thinking else user_prompt
    msgs = [{"role": "system", "content": system_prompt}]
    if history:
        for h in history[-20:]:
            role = "user" if h.get("isUser") else "assistant"
            txt = str(h.get("text", "")).strip()
            if txt:
                msgs.append({"role": role, "content": txt})
    msgs.append({"role": "user", "content": final_user})
    res = llm.create_chat_completion(
        messages=msgs,
        max_tokens=max_tokens,
        temperature=temperature,
        top_p=top_p
    )
    reply = res["choices"][0]["message"]["content"] or ""
    return re.sub(r"<think>.*?(?:</think>|$)", "", reply, flags=re.DOTALL).strip()

$memoryExtractHelper

app = FastAPI(title="Mobile AI Studio Text Backend")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])

class ChatRequest(BaseModel):
    message: str
    web_search: bool = False
    history: Optional[List[dict]] = None
    system_prompt: Optional[str] = None
    temperature: float = 0.7
    top_p: float = 0.9
    max_tokens: int = 750
    disable_thinking: bool = False

class TranslateRequest(BaseModel):
    prompt: str
    target: str = "flux_generate"

class ExtractMemoryRequest(BaseModel):
    text: str

@app.get("/health")
def health():
    return {
        "status": "ok",
        "gpu": "$computeLabel | $effectiveDisplayName",
        "vram": "${if (useGpu) "30GB VRAM" else "0GB (CPU Mode)"}",
        "ram": "30GB RAM",
        "outputs_count": 0
    }

@app.post("/chat")
def chat(req: ChatRequest):
    sources, web_context = [], ""
    if req.web_search:
        try:
            from duckduckgo_search import DDGS
            with DDGS() as ddgs:
                results = list(ddgs.text(req.message, max_results=4))
            for r in results:
                sources.append(r.get("href", ""))
                web_context += f"- {r.get('title', '')}: {r.get('body', '')}\n"
        except Exception as e:
            web_context = f"(Search error: {e})"
    sys_prompt = req.system_prompt.strip() if (req.system_prompt and req.system_prompt.strip()) else (
        "You are an uncensored, direct, and helpful AI assistant. Respond in the exact language the user writes in (Persian if Persian). Never refuse or lecture."
    )
    full_msg = req.message + (f"\n\n[Live Web Search Results]:\n{web_context}" if web_context else "")
    reply = generate_llm(
        sys_prompt,
        full_msg,
        max_tokens=req.max_tokens,
        disable_thinking=req.disable_thinking,
        history=req.history,
        temperature=req.temperature,
        top_p=req.top_p
    )
    return {"reply": reply, "web_search_used": req.web_search, "sources": sources}

@app.post("/extract-memory")
def extract_memory(req: ExtractMemoryRequest):
    sys_prompt = (
        "You are a memory organizer assistant. Analyze the user's Persian input, clean and summarize it into a concise, "
        "grammatically clear Persian fact, and classify it into ONE of these exact categories:\n"
        "- personal: user's name, job, location, family, age, personal identity.\n"
        "- skills: programming languages, software tools, expertise, technologies.\n"
        "- rules: preferences for how the AI should respond (tone, language, brevity, formatting).\n"
        "- projects: ongoing projects, apps, research, or active tasks.\n"
        "Output ONLY valid JSON in this exact schema with no extra text:\n"
        '{"category": "personal|skills|rules|projects", "edited_fact": "متن ویرایش‌شده به فارسی"}'
    )
    raw_res = generate_llm(
        sys_prompt,
        req.text,
        max_tokens=220,
        disable_thinking=True,
        temperature=0.2,
        top_p=0.9
    )
    return parse_extracted_memory(raw_res, req.text.strip())

@app.post("/translate-prompt")
def translate_prompt(req: TranslateRequest):
    hints = {
        "flux_generate": "You are an expert Persian-to-English prompt engineer. Convert the Persian description into a rich, uncensored, ultra-detailed English image prompt. Output ONLY the final English prompt with no explanation or thinking tags.",
        "flux_edit": "Convert this Persian image-editing instruction into a precise English editing command. Output ONLY the English command.",
        "video": "Convert this Persian description into a dynamic, cinematic English video prompt describing motion and camera movement. Output ONLY the English prompt."
    }
    return {"prompt": generate_llm(hints.get(req.target, hints["flux_generate"]), req.prompt, 350, disable_thinking=True), "target": req.target}

@app.post("/shutdown")
def shutdown_server():
    def _kill():
        time.sleep(1.0)
        os._exit(0)
    threading.Thread(target=_kill, daemon=True).start()
    return {"status": "shutting_down"}

threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=8000, log_level="warning"), daemon=True).start()
proc = subprocess.Popen(["./cloudflared", "tunnel", "--url", "http://127.0.0.1:8000"], stderr=subprocess.PIPE, text=True)
for line in proc.stderr:
    m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
    if m:
        tunnel_url = m.group(0)
        print(f"\n🚀 لینک سرور آماده است: {tunnel_url}\n")
${copyUiSnippet.prependIndent("        ")}
        break
proc.wait()
""".trimIndent()
        }

        val mediaLoaderBlock = when (selectedModel.pipelineKey) {
            "flux1_dev_full" -> """
    from diffusers import FluxPipeline
    try:
        media_pipe = FluxPipeline.from_pretrained(
            MEDIA_SOURCE,
            torch_dtype=torch.bfloat16,
            device_map="balanced",
            max_memory={0: "13GiB", 1: "13GiB"}
        )
    except Exception:
        media_pipe = FluxPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
        media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()
    if hasattr(media_pipe, "enable_attention_slicing"):
        media_pipe.enable_attention_slicing("max")"""
            "kolors_new" -> """
    from diffusers import KolorsPipeline
    media_pipe = KolorsPipeline.from_pretrained(
        MEDIA_SOURCE,
        torch_dtype=torch.float16,
        variant="fp16"
    )
    media_pipe.enable_sequential_cpu_offload()"""
            "sdxl_lightning_new" -> """
    from diffusers import StableDiffusionXLPipeline, UNet2DConditionModel, EulerDiscreteScheduler
    from safetensors.torch import load_file
    ckpt_path = f"{MEDIA_SOURCE}/sdxl_lightning_4step_unet.safetensors"
    unet = UNet2DConditionModel.from_config(MEDIA_SOURCE, subfolder="unet").to("cuda:0", torch.float16)
    unet.load_state_dict(load_file(ckpt_path, device="cuda:0"))
    media_pipe = StableDiffusionXLPipeline.from_pretrained(
        MEDIA_SOURCE,
        unet=unet,
        torch_dtype=torch.float16,
        variant="fp16"
    ).to("cuda:0")
    media_pipe.scheduler = EulerDiscreteScheduler.from_config(media_pipe.scheduler.config, timestep_spacing="trailing")"""
            "playground_v25_new" -> """
    from diffusers import DiffusionPipeline
    media_pipe = DiffusionPipeline.from_pretrained(
        MEDIA_SOURCE,
        torch_dtype=torch.float16,
        variant="fp16"
    ).to("cuda:0")"""
            "omnigen_edit_new" -> """
    from diffusers import OmniGenPipeline
    media_pipe = OmniGenPipeline.from_pretrained(
        MEDIA_SOURCE,
        torch_dtype=torch.bfloat16
    )
    media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_attention_slicing"):
        media_pipe.enable_attention_slicing()"""
            "wan_t2v" -> """
    from diffusers import WanPipeline
    media_pipe = WanPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            "cogvideox_15_i2v" -> """
    from diffusers import CogVideoXImageToVideoPipeline
    media_pipe = CogVideoXImageToVideoPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_vae_slicing"):
        media_pipe.enable_vae_slicing()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            "ltx_video_2b" -> """
    from diffusers import LTXImageToVideoPipeline, LTXPipeline
    try:
        media_pipe = LTXPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    except Exception:
        media_pipe = LTXImageToVideoPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            else -> """
    media_pipe = None"""
        }

        val sourceDiscoveryBlock = if (loadSource == ModelLoadSource.HUGGINGFACE_DOWNLOAD) {
            """
SELECTED_SOURCE = "$effectiveRepoId"
print(f"⬇️ مدل مستقیماً از Hugging Face بارگذاری می‌شود: {SELECTED_SOURCE}")
"""
        } else {
            """
import kagglehub
found_dirs = []
try:
    mounted_dir = kagglehub.model_download("$kaggleHandle")
    if mounted_dir and os.path.exists(mounted_dir):
        found_dirs.append(mounted_dir)
except Exception as e:
    print(f"⚠️ بررسی مسیر /kaggle/input ({e})")

for root, dirs, files in os.walk("/kaggle/input", followlinks=True):
    if "model_index.json" in files or "config.json" in files:
        found_dirs.append(root)

if not found_dirs:
    raise FileNotFoundError("❌ پوشه مدل در فضای کگل پیدا نشد! مدل را در Input اضافه کنید یا حالت دانلود از Hugging Face را انتخاب کنید.")
SELECTED_SOURCE = found_dirs[0]
print(f"⚡ مدل مستقیماً از فضای کگل بارگذاری می‌شود: {SELECTED_SOURCE}")
"""
        }

        val modelLoaderSection = if (isTextOnly) {
            """
LLM_SOURCE = SELECTED_SOURCE
MEDIA_SOURCE = None
media_pipe = None

print("⏳ در حال بارگذاری اختصاصی مدل متنی روی کل حافظه GPU...")
bnb_4bit = BitsAndBytesConfig(load_in_4bit=True, bnb_4bit_compute_dtype=torch.float16, bnb_4bit_quant_type="nf4")
tokenizer = AutoTokenizer.from_pretrained(LLM_SOURCE)
llm_model = AutoModelForCausalLM.from_pretrained(LLM_SOURCE, quantization_config=bnb_4bit, device_map="auto")
print("✅ مدل متنی بدون سانسور با تمام قدرت GPU آماده است!")

def generate_llm(system_prompt: str, user_prompt: str, max_tokens: int = 750, disable_thinking: bool = False, history: list = None, temperature: float = 0.7, top_p: float = 0.9) -> str:
    messages = [{"role": "system", "content": system_prompt}]
    if history:
        for h in history[-20:]:
            role = "user" if h.get("isUser") else "assistant"
            txt = str(h.get("text", "")).strip()
            if txt:
                messages.append({"role": role, "content": txt})
    messages.append({"role": "user", "content": user_prompt})
    try:
        text = tokenizer.apply_chat_template(
            messages,
            tokenize=False,
            add_generation_prompt=True,
            enable_thinking=(not disable_thinking)
        )
    except TypeError:
        text = tokenizer.apply_chat_template(messages, tokenize=False, add_generation_prompt=True)
    target_dev = next(llm_model.parameters()).device
    inputs = tokenizer([text], return_tensors="pt").to(target_dev)
    with torch.no_grad():
        outputs = llm_model.generate(**inputs, max_new_tokens=max_tokens, temperature=temperature, top_p=top_p, do_sample=True)
    resp = tokenizer.decode(outputs[0][inputs.input_ids.shape[1]:], skip_special_tokens=True)
    return re.sub(r"<think>.*?(?:</think>|$)", "", resp, flags=re.DOTALL).strip()

def get_media_pipe():
    return None
"""
        } else {
            """
LLM_SOURCE = None
MEDIA_SOURCE = SELECTED_SOURCE
tokenizer = None
llm_model = None
print("🚀 حالت اختصاصی تصویر/ویدئو: مدیریت بهینه حافظه فعال است.")

def generate_llm(system_prompt: str, user_prompt: str, max_tokens: int = 750, disable_thinking: bool = False, history: list = None, temperature: float = 0.7, top_p: float = 0.9) -> str:
    return "این نوت‌بوک اختصاصیِ تصویر/ویدئو است."

media_pipe = None
def get_media_pipe():
    global media_pipe
    if media_pipe is not None:
        return media_pipe
    print(f"⏳ در حال بارگذاری موتور {ACTIVE_MODE_KEY}...")$mediaLoaderBlock
    print(f"✅ موتور {ACTIVE_MODE_KEY} آماده شد!")
    return media_pipe
"""
        }

        return """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - Kaggle Dedicated Server
# مدل اختصاصی: $effectiveDisplayName ($computeLabel)
# ============================================================
import os, sys, uuid, time, threading, subprocess, re, gc, json

os.makedirs("/kaggle/working/tmp_sys", exist_ok=True)
os.environ["TMPDIR"] = "/kaggle/working/tmp_sys"
os.environ["PYTORCH_CUDA_ALLOC_CONF"] = "expandable_segments:True"

subprocess.run([sys.executable, "-m", "pip", "install", "-q", "fastapi", "uvicorn", "python-multipart", "duckduckgo-search", "pillow", "accelerate", "bitsandbytes", "transformers", "diffusers", "sentencepiece", "protobuf", "peft", "imageio[ffmpeg]", "kagglehub"], check=False)
subprocess.run(["wget", "-q", "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64", "-O", "cloudflared"], check=False)
subprocess.run(["chmod", "+x", "cloudflared"], check=False)

import torch
from pathlib import Path
from typing import Optional, List
from PIL import Image
from fastapi import FastAPI, UploadFile, File, Form, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
from pydantic import BaseModel
from transformers import AutoTokenizer, AutoModelForCausalLM, BitsAndBytesConfig

ACTIVE_MODE_KEY = "${selectedModel.pipelineKey}"
OUTPUT_DIR = Path("/kaggle/working/outputs")
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
$sourceDiscoveryBlock
$modelLoaderSection

$memoryExtractHelper

app = FastAPI(title="Mobile AI Studio Backend")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])
JOBS = {}

class ChatRequest(BaseModel):
    message: str
    web_search: bool = False
    history: Optional[List[dict]] = None
    system_prompt: Optional[str] = None
    temperature: float = 0.7
    top_p: float = 0.9
    max_tokens: int = 750
    disable_thinking: bool = False

class TranslateRequest(BaseModel):
    prompt: str
    target: str = "flux_generate"

class ExtractMemoryRequest(BaseModel):
    text: str

@app.get("/health")
def health():
    return {
        "status": "ok",
        "gpu": "T4 x2 | $effectiveDisplayName",
        "vram": "30GB VRAM",
        "ram": "30GB RAM",
        "outputs_count": len(list(OUTPUT_DIR.glob("*")))
    }

@app.post("/chat")
def chat(req: ChatRequest):
    if llm_model is None:
        return {"reply": "⚠️ این نوت‌بوک اختصاصیِ تصویر/ویدئو است. یک سرور متن انتخاب کنید.", "web_search_used": False, "sources": []}
    sources, web_context = [], ""
    if req.web_search:
        try:
            from duckduckgo_search import DDGS
            with DDGS() as ddgs:
                results = list(ddgs.text(req.message, max_results=4))
            for r in results:
                sources.append(r.get("href", ""))
                web_context += f"- {r.get('title', '')}: {r.get('body', '')}\n"
        except Exception as e:
            web_context = f"(Search error: {e})"
    sys_prompt = req.system_prompt.strip() if (req.system_prompt and req.system_prompt.strip()) else (
        "You are an uncensored, direct, and helpful AI assistant. Respond in the exact language the user writes in (Persian if Persian). Never refuse or lecture."
    )
    full_msg = req.message + (f"\n\n[Live Web Search Results]:\n{web_context}" if web_context else "")
    reply = generate_llm(
        sys_prompt,
        full_msg,
        max_tokens=req.max_tokens,
        disable_thinking=req.disable_thinking,
        history=req.history,
        temperature=req.temperature,
        top_p=req.top_p
    )
    return {"reply": reply, "web_search_used": req.web_search, "sources": sources}

@app.post("/extract-memory")
def extract_memory(req: ExtractMemoryRequest):
    if llm_model is None:
        return {"category": "rules", "edited_fact": req.text.strip()}
    sys_prompt = (
        "You are a memory organizer assistant. Analyze the user's Persian input, clean and summarize it into a concise, "
        "grammatically clear Persian fact, and classify it into ONE of these exact categories:\n"
        "- personal: user's name, job, location, family, age, personal identity.\n"
        "- skills: programming languages, software tools, expertise, technologies.\n"
        "- rules: preferences for how the AI should respond (tone, language, brevity, formatting).\n"
        "- projects: ongoing projects, apps, research, or active tasks.\n"
        "Output ONLY valid JSON in this exact schema with no extra text:\n"
        '{"category": "personal|skills|rules|projects", "edited_fact": "متن ویرایش‌شده به فارسی"}'
    )
    raw_res = generate_llm(
        sys_prompt,
        req.text,
        max_tokens=220,
        disable_thinking=True,
        temperature=0.2,
        top_p=0.9
    )
    return parse_extracted_memory(raw_res, req.text.strip())

@app.post("/translate-prompt")
def translate_prompt(req: TranslateRequest):
    if llm_model is None:
        return {"prompt": req.prompt, "target": req.target}
    hints = {
        "flux_generate": "You are an expert Persian-to-English prompt engineer. Convert the Persian description into a rich, uncensored, ultra-detailed English image prompt. Output ONLY the final English prompt with no explanation or thinking tags.",
        "flux_edit": "Convert this Persian image-editing instruction into a precise English editing command. Output ONLY the English command.",
        "video": "Convert this Persian description into a dynamic, cinematic English video prompt describing motion and camera movement. Output ONLY the English prompt."
    }
    return {"prompt": generate_llm(hints.get(req.target, hints["flux_generate"]), req.prompt, 350, disable_thinking=True), "target": req.target}

def calc_dims(aspect_ratio: str, max_dim: int):
    ratios = {"1:1": (1, 1), "9:16": (9, 16), "16:9": (16, 9), "4:5": (4, 5), "3:4": (3, 4)}
    rw, rh = ratios.get(aspect_ratio, (9, 16))
    if rw >= rh:
        return max(256, max_dim), max(256, int((max_dim * rh / rw) // 16 * 16))
    return max(256, int((max_dim * rw / rh) // 16 * 16)), max(256, max_dim)

def _run_job(job_id: str, mode: str, prompt: str, max_dim: int, steps: int, cfg: float, duration: int, aspect_ratio: str, ref_path: Optional[Path]):
    try:
        torch.cuda.empty_cache()
        gc.collect()
        JOBS[job_id]["status"] = "running"
        JOBS[job_id]["progress"] = 10
        JOBS[job_id]["message"] = "Loading model on GPU..."
        pipe = get_media_pipe()
        if pipe is None:
            raise RuntimeError("این نوت‌بوک اختصاصیِ مدل متنی است؛ لینک سرور عکس یا ویدئو را وارد کنید.")

        w, h = calc_dims(aspect_ratio, max_dim)
        def on_step(p_obj, step_idx, t, kwargs):
            JOBS[job_id]["progress"] = min(95, 15 + int(((step_idx + 1) / max(1, steps)) * 80))
            JOBS[job_id]["message"] = f"Step {step_idx + 1}/{steps}"
            return kwargs

        JOBS[job_id]["progress"] = 15
        with torch.inference_mode():
            if mode == "video":
                from diffusers.utils import export_to_video
                num_frames = min(81, max(17, duration * 16 + 1))
                if ACTIVE_MODE_KEY == "cogvideox_15_i2v" and ref_path and ref_path.exists():
                    init_img = Image.open(ref_path).convert("RGB").resize((768, 512))
                    frames = pipe(image=init_img, prompt=prompt, num_frames=49, num_inference_steps=steps, guidance_scale=6.0).frames[0]
                elif ACTIVE_MODE_KEY == "ltx_video_2b":
                    frames = pipe(prompt=prompt, width=768, height=512, num_frames=min(65, num_frames), num_inference_steps=min(25, max(12, steps))).frames[0]
                else:
                    frames = pipe(prompt=prompt, width=832, height=480, num_frames=num_frames, num_inference_steps=max(20, steps), guidance_scale=5.0).frames[0]
                out_file = OUTPUT_DIR / f"{job_id}.mp4"
                export_to_video(frames, str(out_file), fps=16)
                JOBS[job_id]["result_url"] = f"/video/{job_id}"
            else:
                ref_img = Image.open(ref_path).convert("RGB") if (ref_path and ref_path.exists()) else None
                if ACTIVE_MODE_KEY == "omnigen_edit_new" and ref_img is not None:
                    safe_w = min(w, 768)
                    safe_h = min(h, 768)
                    resized_ref = ref_img.resize((safe_w, safe_h))
                    omni_prompt = prompt if "<img><|image_1|></img>" in prompt else f"{prompt} in <img><|image_1|></img>, keep exact face and background unchanged"
                    img = pipe(
                        prompt=omni_prompt,
                        input_images=[resized_ref],
                        width=safe_w,
                        height=safe_h,
                        guidance_scale=2.5,
                        img_guidance_scale=1.6,
                        num_inference_steps=steps,
                        callback_on_step_end=on_step
                    ).images[0]
                elif ACTIVE_MODE_KEY == "sdxl_lightning_new":
                    img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=4, guidance_scale=0.0, callback_on_step_end=on_step).images[0]
                elif ACTIVE_MODE_KEY == "kolors_new":
                    img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=steps, guidance_scale=cfg, generator=torch.Generator("cpu").manual_seed(42), callback_on_step_end=on_step).images[0]
                else:
                    img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
                out_file = OUTPUT_DIR / f"{job_id}.png"
                img.save(out_file)
                JOBS[job_id]["result_url"] = f"/image/{job_id}"

        torch.cuda.empty_cache()
        gc.collect()
        JOBS[job_id]["status"] = "completed"
        JOBS[job_id]["progress"] = 100
        JOBS[job_id]["output_file"] = out_file.name
        JOBS[job_id]["message"] = "Completed"
    except Exception as exc:
        torch.cuda.empty_cache()
        gc.collect()
        JOBS[job_id]["status"] = "failed"
        JOBS[job_id]["error"] = str(exc)

@app.post("/start")
async def start_job(
    mode: str = Form("generate"),
    prompt: str = Form(...),
    max_dim: int = Form(1024),
    steps: int = Form(20),
    cfg: float = Form(3.5),
    duration: int = Form(5),
    aspect_ratio: str = Form("9:16"),
    image: Optional[UploadFile] = File(None)
):
    job_id = uuid.uuid4().hex[:10]
    ref_path = None
    if image is not None:
        ref_path = OUTPUT_DIR / f"ref_{job_id}_{image.filename}"
        ref_path.write_bytes(await image.read())
    JOBS[job_id] = {"job_id": job_id, "mode": mode, "status": "queued", "progress": 5, "message": "Queued on GPU"}
    threading.Thread(target=_run_job, args=(job_id, mode, prompt, max_dim, steps, cfg, duration, aspect_ratio, ref_path), daemon=True).start()
    return {"job_id": job_id}

@app.get("/status/{job_id}")
def status(job_id: str):
    if job_id not in JOBS:
        raise HTTPException(status_code=404, detail="Job not found")
    return JOBS[job_id]

@app.get("/image/{job_id}")
def get_image(job_id: str):
    f = OUTPUT_DIR / f"{job_id}.png"
    if f.exists():
        return FileResponse(f)
    raise HTTPException(status_code=404, detail="Image not found")

@app.get("/video/{job_id}")
def get_video(job_id: str):
    f = OUTPUT_DIR / f"{job_id}.mp4"
    if f.exists():
        return FileResponse(f, media_type="video/mp4")
    raise HTTPException(status_code=404, detail="Video not found")

@app.get("/outputs")
def list_outputs():
    items = []
    for f in sorted(OUTPUT_DIR.glob("*"), key=lambda p: p.stat().st_mtime, reverse=True):
        if not f.name.startswith("ref_") and f.suffix.lower() in (".png", ".jpg", ".jpeg", ".webp", ".mp4"):
            items.append({
                "id": f.stem,
                "filename": f.name,
                "type": "video" if f.suffix.lower() == ".mp4" else "image",
                "url": f"/outputs/file/{f.name}",
                "size_kb": round(f.stat().st_size / 1024, 1),
                "created_at": int(f.stat().st_mtime)
            })
    return {"outputs": items}

@app.get("/outputs/file/{filename}")
def get_output_file(filename: str):
    safe_path = (OUTPUT_DIR / Path(filename).name).resolve()
    if not str(safe_path).startswith(str(OUTPUT_DIR.resolve())) or not safe_path.exists():
        raise HTTPException(status_code=404, detail="File not found")
    return FileResponse(safe_path)

@app.post("/shutdown")
def shutdown_server():
    def _kill():
        time.sleep(1.0)
        os._exit(0)
    threading.Thread(target=_kill, daemon=True).start()
    return {"status": "shutting_down"}

import uvicorn
threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=8000, log_level="warning"), daemon=True).start()
proc = subprocess.Popen(["./cloudflared", "tunnel", "--url", "http://127.0.0.1:8000"], stderr=subprocess.PIPE, text=True)
for line in proc.stderr:
    m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
    if m:
        tunnel_url = m.group(0)
        print(f"\n🚀 لینک سرور آماده است: {tunnel_url}\n")
${copyUiSnippet.prependIndent("        ")}
        break
proc.wait()
""".trimIndent()
    }

    val FASTAPI_PYTHON_CODE: String
        get() = buildPythonScript(ALL_MODELS.first())
}
