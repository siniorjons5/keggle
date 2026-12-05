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
        // ==================== بخش ۱A: چت ساده و ترجمه پرامپت (بدون گرافیک / CPU رایگان) ====================
        AiModelSpec(
            id = "gemma4_e4b_abliterated_cpu",
            name = "CPU | Gemma 4 E4B Abliterated (چت ساده بدون گرافیک)",
            repoId = "mradermacher/Huihui-gemma-4-E4B-it-abliterated-GGUF",
            kaggleSlug = "gemma4-e4b-abliterated-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۴.۵ میلیاردی GGUF (بدون مصرف GPU)",
            sizeInfo = "ذخیره در کگل (~3.5 GB) | اجرا روی CPU رایگان",
            bestFor = "چت روزمره بدون سانسور، پاسخ‌گویی سریع و ترجمه پرامپت بدون مصرف سهمیه GPU",
            strengths = "ذخیره‌شده در Private Models، استارت سریع بدون نیاز به روشن کردن کارت گرافیک",
            usageNotes = "سهمیه ۳۰ ساعته GPU را مصرف نمی‌کند؛ ایده‌آل برای چت‌های معمولی و ترجمه پرامپت.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "qwen3_8b_cpu",
            name = "CPU | Qwen3-8B Abliterated (فارسی قوی بدون گرافیک)",
            repoId = "mradermacher/Huihui-Qwen3-8B-abliterated-v2-GGUF",
            kaggleSlug = "qwen3-8b-abliterated-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی GGUF (بدون مصرف GPU)",
            sizeInfo = "ذخیره در کگل (~5.0 GB) | اجرا روی CPU رایگان",
            bestFor = "چت فارسی روان، جستجوی وب و پرامپت‌نویسی بدون روشن کردن گرافیک",
            strengths = "درک عالی زبان محاوره‌ای فارسی و آماده در فضای شخصی کگل",
            usageNotes = "مناسب مکالمات طولانی و ترجمه پرامپت بدون مصرف سهمیه گرافیک.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "gemma4_e4b_cpu",
            name = "CPU | Gemma 4 E4B Instruct (رسمی بدون گرافیک)",
            repoId = "bartowski/google_gemma-4-E4B-it-GGUF",
            kaggleSlug = "gemma4-e4b-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۴.۵ میلیاردی GGUF (بدون مصرف GPU)",
            sizeInfo = "ذخیره در کگل (~3.5 GB) | اجرا روی CPU رایگان",
            bestFor = "پاسخ‌های منظم، دسته‌بندی متن و کارهای عمومی بدون گرافیک",
            strengths = "نسخه استاندارد گوگل ذخیره‌شده در Private Models",
            usageNotes = "بدون نیاز به GPU؛ سریع و پایدار.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "llama31_8b_cpu",
            name = "CPU | Llama-3.1-8B Uncensored (بدون گرافیک)",
            repoId = "Orenguteng/Llama-3.1-8B-Lexi-Uncensored-V2-GGUF",
            kaggleSlug = "llama31-8b-uncensored-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی GGUF (بدون مصرف GPU)",
            sizeInfo = "ذخیره در کگل (~4.9 GB) | اجرا روی CPU رایگان",
            bestFor = "نویسندگی خلاقانه و مکالمه آزاد روی CPU رایگان",
            strengths = "بدون سانسور و ذخیره‌شده در فضای شخصی کگل",
            usageNotes = "بدون مصرف سهمیه GPU.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "qwen25_3b_cpu",
            name = "CPU | Qwen2.5-3B Ultra Fast (فوق‌سریع بدون گرافیک)",
            repoId = "Qwen/Qwen2.5-3B-Instruct-GGUF",
            kaggleSlug = "qwen25-3b-cpu-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۳ میلیاردی GGUF (بدون مصرف GPU)",
            sizeInfo = "ذخیره در کگل (~2.1 GB) | اجرا روی CPU رایگان",
            bestFor = "سریع‌ترین پاسخ‌گویی متنی روی CPU کگل (بالای ۲۰ توکن/ثانیه)",
            strengths = "سبک‌ترین و سریع‌ترین مدل متنی ذخیره‌شده در کگل",
            usageNotes = "ایده‌آل برای ترجمه آنی پرامپت‌های عکس و ویدئو.",
            pipelineKey = "llm_gguf_cpu"
        ),

        // ==================== بخش ۱B: کدینگ و استدلال سنگین (با گرافیک روشن GPU T4 x2) ====================
        AiModelSpec(
            id = "qwen35_27b",
            name = "GPU | Qwen3.5-27B Abliterated (کدینگ و استدلال سنگین)",
            repoId = "huihui-ai/Huihui-Qwen3.5-27B-abliterated",
            kaggleSlug = "qwen35-27b-abliterated",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۷ میلیاردی (نیازمند GPU T4 x2)",
            sizeInfo = "مصرف ۱۷ گیگ VRAM (حالت 4-bit)",
            bestFor = "برنامه‌نویسی پیچیده، معماری نرم‌افزار، پرامپت‌نویسی سینمایی فوق‌حرفه‌ای",
            strengths = "نسل جدید Qwen 3.5 بدون سانسور با قدرت کامل هر دو کارت گرافیک T4",
            usageNotes = "گرافیک T4 x2 را روشن می‌کند؛ پس از پایان کار سرور را متوقف کنید.",
            pipelineKey = "llm_qwen35_27b"
        ),
        AiModelSpec(
            id = "qwen_claude_27b",
            name = "GPU | Qwen3.5-27B Claude-4.6 Reasoning (تخصصی کد)",
            repoId = "Jackrong/Qwen3.5-27B-Claude-4.6-Opus-Reasoning-Distilled-v2",
            kaggleSlug = "qwen35-27b-claude-reasoning",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۷ میلیاردی استدلالی (GPU T4 x2)",
            sizeInfo = "مصرف ۱۷ گیگ VRAM (حالت 4-bit)",
            bestFor = "دیباگ کد، الگوریتم‌نویسی و استدلال چندمرحله‌ای",
            strengths = "تقطیرشده از استدلال Claude 4.6 Opus با دقت بسیار بالا در کدنویسی",
            usageNotes = "مخصوص کارهای کدینگ و تحلیلی روی GPU.",
            pipelineKey = "llm_reasoning"
        ),
        AiModelSpec(
            id = "mistral_nemo_heretic_12b",
            name = "GPU | Mistral-Nemo 12B Heretic Uncensored",
            repoId = "DavidAU/Mistral-Nemo-2407-12B-Thinking-Claude-Gemini-GPT5.2-Uncensored-HERETIC",
            kaggleSlug = "mistral-nemo-12b-heretic",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۱۲.۲ میلیاردی (GPU T4 x2)",
            sizeInfo = "مصرف ۸ گیگ VRAM (حالت 4-bit)",
            bestFor = "کدنویسی سریع، داستان‌پردازی بی‌پرده و استدلال",
            strengths = "سرعت بسیار بالا روی GPU همراه با قدرت استدلال ترکیبی",
            usageNotes = "اجرا روی GPU.",
            pipelineKey = "llm_heretic_12b"
        ),
        AiModelSpec(
            id = "gemma4_26b",
            name = "GPU | Gemma-4 26B-A4B MoE Abliterated",
            repoId = "huihui-ai/Huihui-gemma-4-26B-A4B-it-abliterated",
            kaggleSlug = "gemma4-26b-abliterated",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۶ میلیاردی MoE (GPU T4 x2)",
            sizeInfo = "مصرف ۱۶ گیگ VRAM (حالت 4-bit)",
            bestFor = "کدینگ طولانی، تحلیل فایل و چت حرفه‌ای با حافظه ۲۵۶K",
            strengths = "هوش یک مدل ۲۶ میلیاردی با سرعت معماری MoE",
            usageNotes = "اجرا روی GPU.",
            pipelineKey = "llm_gemma"
        ),

        // ==================== بخش ۲: کار با عکس (ذخیره‌شده در Private Models + آنلاین) ====================
        AiModelSpec(
            id = "playground_v25_new",
            name = "Playground v2.5 Aesthetic (آماده در کگل)",
            repoId = "playgroundai/playground-v2.5-1024px-aesthetic",
            kaggleSlug = "playground-v25-aesthetic",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "مدل زیبایی‌شناختی (SDXL)",
            sizeInfo = "ذخیره در کگل (~6.9 GB) | اجرای فوری روی cuda:0",
            bestFor = "چهره‌های جذاب استودیویی و نورپردازی نرم در زمان کوتاه",
            strengths = "ذخیره‌شده در Private Models؛ بدون دانلود از اینترنت و آماده در چند ثانیه",
            usageNotes = "Steps: 25-30 و CFG: 3.0.",
            pipelineKey = "playground_v25_new"
        ),
        AiModelSpec(
            id = "sdxl_lightning_new",
            name = "SDXL-Lightning 4-Step (آماده در کگل | موشک سرعت)",
            repoId = "ByteDance/SDXL-Lightning",
            kaggleSlug = "sdxl-lightning-4step",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "نسخه ۴ مرحله‌ای (SDXL)",
            sizeInfo = "ذخیره در کگل (~12 GB) | اجرای فوری روی cuda:0",
            bestFor = "تولید آنی تصویر در فقط ۴ مرحله (زیر ۱۰ ثانیه)",
            strengths = "ذخیره‌شده در Private Models؛ سریع‌ترین موتور تولید عکس",
            usageNotes = "حتماً Steps را روی 4 و CFG را روی 0.0 بگذارید.",
            pipelineKey = "sdxl_lightning_new"
        ),
        AiModelSpec(
            id = "omnigen_edit_new",
            name = "OmniGen v1 Edit (آماده در کگل | ویرایش بدون سانسور)",
            repoId = "Shitao/OmniGen-v1-diffusers",
            kaggleSlug = "omnigen-v1-edit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "موتور یکپارچه ویرایش دستوری",
            sizeInfo = "ذخیره در کگل (~15.5 GB) | bfloat16 + Offload",
            bestFor = "تغییر رنگ لباس، استایل و محیط با دستور متنی و حفظ چهره",
            strengths = "ذخیره‌شده در Private Models؛ بدون سانسور و بدون نیاز به ماسک",
            usageNotes = "در تب «ویرایش» عکس مرجع را بدهید. ابعاد ۵۱۲ تا ۷۶۸ عالی است.",
            pipelineKey = "omnigen_edit_new"
        ),
        AiModelSpec(
            id = "kolors_new",
            name = "Kwai-Kolors (آماده در کگل | درک کامل پرامپت)",
            repoId = "Kwai-Kolors/Kolors-diffusers",
            kaggleSlug = "kwai-kolors-fp16",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "مدل استودیویی (ChatGLM)",
            sizeInfo = "ذخیره در کگل (~18 GB) | اجرای fp16 + Offload",
            bestFor = "اجرای دقیق پرامپت‌های طولانی، لباس‌های پرجزئیات و پرتره استودیویی",
            strengths = "ذخیره‌شده در Private Models؛ انکودر متنی ChatGLM بدون برش ۷۷ توکن",
            usageNotes = "Steps: 25 و CFG: 5.0 توصیه می‌شود.",
            pipelineKey = "kolors_new"
        ),
        AiModelSpec(
            id = "flux1_dev_full",
            name = "FLUX.1 [dev] NF4 (آماده در کگل | کیفیت مرجع)",
            repoId = "diffusers/FLUX.1-dev-bnb-4bit",
            kaggleSlug = "flux1-dev-nf4",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی مرجع (12B NF4)",
            sizeInfo = "ذخیره در کگل | توزیع روی T4 x2",
            bestFor = "عکس‌های فوق‌واقع‌گرایانه، بافت طبیعی پوست و کنترل دقیق روی جزئیات",
            strengths = "ذخیره‌شده در Private Models تحت نام flux1-dev-nf4",
            usageNotes = "Steps: 20-28 و CFG: 3.5.",
            pipelineKey = "flux1_dev_full"
        ),
        AiModelSpec(
            id = "flux2_klein",
            name = "FLUX.2 [klein] 4B (نسل جدید فوق‌سریع)",
            repoId = "black-forest-labs/FLUX.2-klein-4B",
            kaggleSlug = "flux2-klein-4b",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۴ میلیاردی نسل جدید (4B)",
            sizeInfo = "مصرف ~۱۳ گیگ VRAM",
            bestFor = "تولید و ویرایش زیر ۲۰ ثانیه با تمام رم آزاد",
            strengths = "رندر آنی در ۴ تا ۸ مرحله",
            usageNotes = "Steps را روی ۴ تا ۸ و CFG را روی ۱.۰ تا ۲.۵ تنظیم کنید.",
            pipelineKey = "flux2_klein"
        ),
        AiModelSpec(
            id = "flux1_kontext",
            name = "FLUX.1 Kontext 12B (ویرایش هوشمند)",
            repoId = "eramth/flux-kontext-4bit",
            kaggleSlug = "flux-kontext-4bit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی تخصصی ویرایش (12B)",
            sizeInfo = "مصرف ~۱۳.۵ گیگ VRAM",
            bestFor = "تغییر ژست، استایل و محیط بدون نیاز به ماسک",
            strengths = "حفظ هویت سوژه در ویرایش تصویر",
            usageNotes = "در تب «ویرایش» عکس مرجع را آپلود کنید (Steps: 20, CFG: 2.5).",
            pipelineKey = "flux1_kontext"
        ),
        AiModelSpec(
            id = "z_image_turbo",
            name = "Z-Image-Turbo 6B (سریع و واقع‌گرایانه)",
            repoId = "Tongyi-MAI/Z-Image-Turbo",
            kaggleSlug = "z-image-turbo-6b",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۶ میلیاردی (6B)",
            sizeInfo = "مصرف ~۱۵ گیگ VRAM",
            bestFor = "تولید سریع پرتره‌های سینمایی در فقط ۸ مرحله",
            strengths = "رندر سریع در حدود ۲۰ ثانیه",
            usageNotes = "Steps را روی ۸ یا ۹ بگذارید.",
            pipelineKey = "z_image_turbo"
        ),

        // ==================== بخش ۳: تولید ویدئو ====================
        AiModelSpec(
            id = "ltx_video_2b",
            name = "LTX-Video 2B (آماده در کگل | سریع‌ترین ویدئو)",
            repoId = "Lightricks/LTX-Video",
            kaggleSlug = "ltx-video-2b",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۲ میلیاردی فوق‌سریع (2B)",
            sizeInfo = "ذخیره در کگل (~7.8 GB) | اجرای فوری روی GPU",
            bestFor = "تولید سریع ویدئوهای روان از متن یا عکس بدون نیاز به دانلود سنگین",
            strengths = "ذخیره‌شده در Private Models تحت نام ltx-video-2b؛ استارت فوری و سرعت رندر بالا",
            usageNotes = "پشتیبانی از متن به ویدئو و عکس به ویدئو.",
            pipelineKey = "ltx_video_2b"
        ),
        AiModelSpec(
            id = "wan_t2v_1_3b",
            name = "Wan 2.1 T2V 1.3B (متن به ویدئو سبک)",
            repoId = "Wan-AI/Wan2.1-T2V-1.3B-Diffusers",
            kaggleSlug = "wan21-1-3b-diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱.۳ میلیاردی (1.3B)",
            sizeInfo = "حجم ~۸.۲ گیگ | مصرف ~۱۰ گیگ VRAM",
            bestFor = "ساخت ویدئو از متن با فیزیک طبیعی و حجم سبک",
            strengths = "مخصوص کارت‌های ۱۶ گیگابایتی مثل T4",
            usageNotes = "مدت ۳ تا ۵ ثانیه و ابعاد 832x480 بهترین نتیجه را می‌دهد.",
            pipelineKey = "wan_t2v"
        ),
        AiModelSpec(
            id = "cogvideox_15_i2v",
            name = "CogVideoX1.5-5B I2V (عکس به ویدئو دقیق)",
            repoId = "THUDM/CogVideoX1.5-5B-I2V",
            kaggleSlug = "cogvideox-15-5b-i2v",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۵ میلیاردی نسل ۱.۵ (5B)",
            sizeInfo = "بهینه‌سازی Sequential Offload",
            bestFor = "تبدیل عکس به ویدئو با حفظ بالای جزئیات و سرعت مناسب",
            strengths = "کیفیت رنگ و حرکت پایدار",
            usageNotes = "در تب «عکس به ویدئو» فریم شروع را انتخاب کنید.",
            pipelineKey = "cogvideox_15_i2v"
        )
    )

    fun buildPythonScript(selectedModel: AiModelSpec, driveFolderId: String = ""): String {
        val cleanDriveId = driveFolderId.trim()
        val hasDrive = cleanDriveId.isNotEmpty()
        val isTextOnly = selectedModel.category == GeneratorCategory.TEXT
        val isCpuGguf = selectedModel.pipelineKey == "llm_gguf_cpu"

        // اگر مدل متنی CPU (GGUF) انتخاب شده باشد، اسکریپت سبک بدون نیاز به GPU تولید می‌شود
        if (isCpuGguf) {
            return """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - Kaggle CPU Text Server
# مدل اختصاصی: ${selectedModel.name}
# تنظیمات Kaggle: Accelerator = None (CPU رایگان) | Internet = On
# ============================================================
import os, sys, glob, uuid, time, threading, subprocess, re
from pathlib import Path
from typing import Optional, List

os.makedirs("/kaggle/working/hf_cache", exist_ok=True)
os.makedirs("/kaggle/working/tmp_sys", exist_ok=True)
os.environ["HF_HUB_DISABLE_XET"] = "1"
os.environ["HF_HOME"] = "/kaggle/working/hf_cache"
os.environ["TMPDIR"] = "/kaggle/working/tmp_sys"

subprocess.run([sys.executable, "-m", "pip", "install", "-q", "fastapi", "uvicorn", "llama-cpp-python", "huggingface_hub", "duckduckgo-search"], check=False)
subprocess.run(["wget", "-q", "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64", "-O", "cloudflared"], check=False)
subprocess.run(["chmod", "+x", "cloudflared"], check=False)

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from llama_cpp import Llama

OUTPUT_DIR = Path("/kaggle/working/outputs")
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

SELECTED_SOURCE = "/kaggle/input/${selectedModel.kaggleSlug}/pytorch/default/1"

def resolve_gguf_file(source_path: str) -> str:
    if os.path.isfile(source_path) and source_path.endswith(".gguf"):
        return source_path
    if os.path.isdir(source_path):
        matches = glob.glob(os.path.join(source_path, "**", "*.gguf"), recursive=True)
        if matches:
            return matches[0]
    from huggingface_hub import list_repo_files, hf_hub_download
    files = [f for f in list_repo_files("${selectedModel.repoId}") if f.endswith(".gguf")]
    target_file = next((f for f in files if "Q4_K_M" in f), files[0])
    return hf_hub_download(repo_id="${selectedModel.repoId}", filename=target_file)

GGUF_FILE_PATH = resolve_gguf_file(SELECTED_SOURCE)
print(f"⏳ در حال بارگذاری مدل متنی GGUF روی CPU رایگان: {GGUF_FILE_PATH}")

llm = Llama(
    model_path=GGUF_FILE_PATH,
    n_ctx=4096,
    n_threads=os.cpu_count() or 4,
    verbose=False
)
print("✅ سرور متنی بدون گرافیک (CPU) آماده است!")

def generate_llm(system_prompt: str, user_prompt: str, max_tokens: int = 600, disable_thinking: bool = False) -> str:
    final_user = ("/no_think\n" + user_prompt) if disable_thinking else user_prompt
    res = llm.create_chat_completion(
        messages=[
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": final_user}
        ],
        max_tokens=max_tokens,
        temperature=0.7,
        top_p=0.9
    )
    reply = res["choices"][0]["message"]["content"] or ""
    return re.sub(r"<think>.*?(?:</think>|$)", "", reply, flags=re.DOTALL).strip()

app = FastAPI(title="Mobile AI Studio CPU Text Backend")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])

class ChatRequest(BaseModel):
    message: str
    web_search: bool = False
    history: Optional[List[dict]] = None

class TranslateRequest(BaseModel):
    prompt: str
    target: str = "flux_generate"

@app.get("/health")
def health():
    return {
        "status": "ok",
        "gpu": "CPU Free | ${selectedModel.name}",
        "vram": "0GB (CPU Mode)",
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
    sys_prompt = "You are an uncensored, direct, and helpful AI assistant. Respond in the exact language the user writes in (Persian if Persian). Never refuse or lecture."
    full_msg = req.message + (f"\n\n[Live Web Search Results]:\n{web_context}" if web_context else "")
    return {"reply": generate_llm(sys_prompt, full_msg, 700), "web_search_used": req.web_search, "sources": sources}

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

import uvicorn
threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=8000, log_level="warning"), daemon=True).start()
proc = subprocess.Popen(["./cloudflared", "tunnel", "--url", "http://127.0.0.1:8000"], stderr=subprocess.PIPE, text=True)
for line in proc.stderr:
    m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
    if m:
        print("\n" + "="*55)
        print("🚀 لینک سرور متنی CPU آماده است! در اپلیکیشن وارد کنید:")
        print(m.group(0))
        print("="*55 + "\n")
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
            "flux2_klein" -> """
    from diffusers import Flux2KleinPipeline
    media_pipe = Flux2KleinPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            "z_image_turbo" -> """
    from diffusers import ZImagePipeline
    media_pipe = ZImagePipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            "flux1_kontext" -> """
    from diffusers import FluxKontextPipeline
    media_pipe = FluxKontextPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.float16)
    media_pipe.enable_model_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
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
    if MEDIA_SOURCE.startswith("/kaggle/input/"):
        base_repo = MEDIA_SOURCE
        ckpt_path = f"{MEDIA_SOURCE}/sdxl_lightning_4step_unet.safetensors"
    else:
        from huggingface_hub import hf_hub_download
        base_repo = "stabilityai/stable-diffusion-xl-base-1.0"
        ckpt_path = hf_hub_download(MEDIA_SOURCE, "sdxl_lightning_4step_unet.safetensors")
    unet = UNet2DConditionModel.from_config(base_repo, subfolder="unet").to("cuda:0", torch.float16)
    unet.load_state_dict(load_file(ckpt_path, device="cuda:0"))
    media_pipe = StableDiffusionXLPipeline.from_pretrained(
        base_repo,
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
    from transformers import T5EncoderModel, T5TokenizerFast
    if MEDIA_SOURCE.startswith("/kaggle/input/") and not os.path.exists(f"{MEDIA_SOURCE}/text_encoder"):
        text_encoder = T5EncoderModel.from_pretrained("google/t5-v1_1-xxl", torch_dtype=torch.bfloat16)
        tokenizer_t5 = T5TokenizerFast.from_pretrained("google/t5-v1_1-xxl")
        media_pipe = LTXPipeline.from_pretrained(
            MEDIA_SOURCE,
            text_encoder=text_encoder,
            tokenizer=tokenizer_t5,
            torch_dtype=torch.bfloat16
        )
    else:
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

        val sourceResolutionSnippet = if (hasDrive) {
            val expectedSubfolder = selectedModel.repoId.replace("/", "__")
            """
import gdown, requests
from bs4 import BeautifulSoup

LOCAL_MODEL_DIR = "/kaggle/working/models_cache/$expectedSubfolder"
os.makedirs("/kaggle/working/models_cache", exist_ok=True)

def find_child_folder_id(parent_id: str, target_name: str):
    url = f"https://drive.google.com/drive/folders/{parent_id}"
    resp = requests.get(url, headers={"User-Agent": "Mozilla/5.0"}, timeout=30)
    soup = BeautifulSoup(resp.text, "html.parser")
    for el in soup.find_all(attrs={"data-id": True}):
        if target_name in el.get_text(" ", strip=True):
            return el["data-id"]
    m = re.search(r'"([a-zA-Z0-9_-]{25,})"[^\{\}]*?"' + re.escape(target_name) + r'"', resp.text)
    if m:
        return m.group(1)
    m2 = re.search(r'"' + re.escape(target_name) + r'"[^\{\}]*?"([a-zA-Z0-9_-]{25,})"', resp.text)
    return m2.group(1) if m2 else None

if not os.path.exists(LOCAL_MODEL_DIR):
    print("🔍 در حال یافتن آیدی اختصاصی پوشه '$expectedSubfolder' در Google Drive...")
    target_folder_id = find_child_folder_id("$cleanDriveId", "$expectedSubfolder")
    if not target_folder_id:
        raise RuntimeError("پوشه '$expectedSubfolder' در این مسیر گوگل درایو پیدا نشد!")
    print(f"📥 در حال دانلود مستقیم مدل (ID: {target_folder_id})...")
    gdown.download_folder(id=target_folder_id, output=LOCAL_MODEL_DIR, quiet=False, use_cookies=False)

SELECTED_SOURCE = LOCAL_MODEL_DIR
"""
        } else {
            """
KAGGLE_PRIVATE_PATH = "/kaggle/input/${selectedModel.kaggleSlug}/pytorch/default/1"
if os.path.exists(KAGGLE_PRIVATE_PATH) and any(os.scandir(KAGGLE_PRIVATE_PATH)):
    SELECTED_SOURCE = KAGGLE_PRIVATE_PATH
    print(f"⚡ مدل آماده از Kaggle Private Models بارگذاری می‌شود: {SELECTED_SOURCE}")
else:
    SELECTED_SOURCE = "${selectedModel.repoId}"
    print(f"🌐 مدل از Hugging Face بارگذاری می‌شود: {SELECTED_SOURCE}")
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

def generate_llm(system_prompt: str, user_prompt: str, max_tokens: int = 600, disable_thinking: bool = False) -> str:
    messages = [{"role": "system", "content": system_prompt}, {"role": "user", "content": user_prompt}]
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
        outputs = llm_model.generate(**inputs, max_new_tokens=max_tokens, temperature=0.7, top_p=0.9, do_sample=True)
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

def generate_llm(system_prompt: str, user_prompt: str, max_tokens: int = 600, disable_thinking: bool = False) -> str:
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
# مدل اختصاصی: ${selectedModel.name} (${selectedModel.paramsBillion})
# تنظیمات Kaggle: Accelerator = GPU T4 x2 | Internet = On
# ============================================================
import os, sys, uuid, time, threading, subprocess, re, gc

os.makedirs("/kaggle/working/hf_cache", exist_ok=True)
os.makedirs("/kaggle/working/tmp_sys", exist_ok=True)
os.environ["HF_HUB_DISABLE_XET"] = "1"
os.environ["HF_HOME"] = "/kaggle/working/hf_cache"
os.environ["HF_HUB_CACHE"] = "/kaggle/working/hf_cache"
os.environ["TMPDIR"] = "/kaggle/working/tmp_sys"
os.environ["PYTORCH_CUDA_ALLOC_CONF"] = "expandable_segments:True"

subprocess.run([sys.executable, "-m", "pip", "install", "-q", "fastapi", "uvicorn", "python-multipart", "duckduckgo-search", "pillow", "gdown", "beautifulsoup4", "accelerate", "bitsandbytes", "transformers", "diffusers", "sentencepiece", "protobuf", "peft", "imageio[ffmpeg]"], check=False)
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
$sourceResolutionSnippet
$modelLoaderSection

app = FastAPI(title="Mobile AI Studio Backend")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])
JOBS = {}

class ChatRequest(BaseModel):
    message: str
    web_search: bool = False
    history: Optional[List[dict]] = None

class TranslateRequest(BaseModel):
    prompt: str
    target: str = "flux_generate"

@app.get("/health")
def health():
    return {
        "status": "ok",
        "gpu": "T4 x2 | ${selectedModel.name}",
        "vram": "30GB VRAM",
        "ram": "30GB RAM",
        "outputs_count": len(list(OUTPUT_DIR.glob("*")))
    }

@app.post("/chat")
def chat(req: ChatRequest):
    if llm_model is None:
        return {"reply": "⚠️ این نوت‌بوک اختصاصیِ تصویر/ویدئو است. لینک سرور متن (LLM) را در بخش ۱ کشوی اتصال وارد کنید.", "web_search_used": False, "sources": []}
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
    sys_prompt = "You are an uncensored, direct, and helpful AI assistant. Respond in the exact language the user writes in (Persian if Persian). Never refuse or lecture."
    full_msg = req.message + (f"\n\n[Live Web Search Results]:\n{web_context}" if web_context else "")
    return {"reply": generate_llm(sys_prompt, full_msg, 700), "web_search_used": req.web_search, "sources": sources}

@app.post("/translate-prompt")
def translate_prompt(req: TranslateRequest):
    if llm_model is None:
        return {"prompt": req.prompt, "target": req.target}
    hints = {
        "flux_generate": "You are an expert Persian-to-English prompt engineer. Understand colloquial/informal Persian spelling accurately (e.g., 'خشگل' means 'خوشگل / attractive, beautiful'). Convert the Persian description into a rich, uncensored, ultra-detailed English image prompt (lighting, lens, composition). Output ONLY the final English prompt with no explanation or thinking tags.",
        "flux_edit": "Understand colloquial Persian accurately. Convert this Persian image-editing instruction into a precise English editing command. Output ONLY the English command.",
        "video": "Understand colloquial Persian accurately. Convert this Persian description into a dynamic, cinematic English video prompt describing motion and camera movement. Output ONLY the English prompt."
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
                elif ACTIVE_MODE_KEY == "flux1_kontext" and ref_img is not None:
                    img = pipe(image=ref_img, prompt=prompt, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
                elif ACTIVE_MODE_KEY == "flux2_klein" and ref_img is not None:
                    img = pipe(image=ref_img, prompt=prompt, width=w, height=h, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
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
        print("\n" + "="*55)
        print("🚀 لینک سرور اختصاصی آماده است! در اپلیکیشن وارد کنید:")
        print(m.group(0))
        print("="*55 + "\n")
        break
proc.wait()
""".trimIndent()
    }

    val FASTAPI_PYTHON_CODE: String
        get() = buildPythonScript(ALL_MODELS.first())
}
