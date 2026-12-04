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
        // ==================== بخش ۱: کار با متن ====================
        AiModelSpec(
            id = "qwen3_8b",
            name = "Qwen3-8B Abliterated (سریع و مقیم)",
            repoId = "huihui-ai/Huihui-Qwen3-8B-abliterated-v2",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی (8B)",
            sizeInfo = "حجم ~۸.۵ گیگ | مصرف ۵.۵ گیگ VRAM",
            bestFor = "مترجم پرامپت فارسی به انگلیسی + چت سریع و جستجوی وب",
            strengths = "بدون سانسور، فوق‌سریع (~۵۰ توکن/ثانیه)، جا شدن روی یک گرافیک T4 با فضای آزاد زیاد",
            usageNotes = "بهترین گزینه برای شروع سریع؛ در کمتر از ۴۰ ثانیه آماده می‌شود و بدون هیچ محدودیتی پرامپت‌های فارسی را به انگلیسی سینمایی تبدیل می‌کند.",
            pipelineKey = "llm_8b"
        ),
        AiModelSpec(
            id = "mistral_nemo_heretic_12b",
            name = "Mistral-Nemo 12B Heretic Uncensored (نویسنده و متفکر)",
            repoId = "DavidAU/Mistral-Nemo-2407-12B-Thinking-Claude-Gemini-GPT5.2-Uncensored-HERETIC",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۱۲.۲ میلیاردی (12B)",
            sizeInfo = "حجم ~۲۴.۵ گیگ | مصرف ۸ گیگ VRAM (حالت 4-bit)",
            bestFor = "داستان‌پردازی بی‌پرده، پرامپت‌نویسی سینمایی و استدلال سریع",
            strengths = "سانسورزدایی شده با روش Heretic، آموزش‌دیده با داده‌های Claude/Gemini/GPT-5.2، تفکر کوتاه و دقیق",
            usageNotes = "قبل از پاسخ یک بلوک کوتاه تفکر تولید می‌کند که باعث افزایش چشمگیر جزئیات و دقت پرامپت‌ها می‌شود. روی یک T4 به راحتی در کنار مدل‌های عکس اجرا می‌شود.",
            pipelineKey = "llm_heretic_12b"
        ),
        AiModelSpec(
            id = "gemma4_12b",
            name = "Gemma-4 12B Abliterated (متعادل و خوش‌فکر)",
            repoId = "huihui-ai/Huihui-gemma-4-12B-it-abliterated",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۱۲ میلیاردی (12B)",
            sizeInfo = "حجم ~۲۴ گیگ | مصرف ۸.۵ گیگ VRAM (حالت 4-bit)",
            bestFor = "نگارش روان فارسی، خلاصه‌سازی و پرامپت‌نویسی دقیق",
            strengths = "نسل جدید خانواده Gemma بدون سانسور با سرعت بالا و درک خوب زبان فارسی",
            usageNotes = "گزینه‌ای متعادل بین سرعت مدل ۸ میلیاردی و هوش مدل‌های ۲۷ میلیاردی؛ با سرعت بالا روی T4 اجرا می‌شود.",
            pipelineKey = "llm_gemma_12b"
        ),
        AiModelSpec(
            id = "gpt_oss_20b",
            name = "OpenAI GPT-OSS 20B (استدلال و تحلیل)",
            repoId = "openai/gpt-oss-20b",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۰ میلیاردی (20B)",
            sizeInfo = "حجم ~۴۱ گیگ | مصرف ۱۳.۵ گیگ VRAM (حالت 4-bit)",
            bestFor = "تحلیل‌های منطقی، کدنویسی و پاسخ‌گویی ساختارمند",
            strengths = "مدل متن‌باز ۲۰ میلیاردی با دقت بالا در دستورپذیری و استدلال گام‌به‌گام",
            usageNotes = "به صورت خودکار روی دو گرافیک T4 توزیع می‌شود تا بدون فشار به حافظه با سرعت مناسب پاسخ دهد.",
            pipelineKey = "llm_gpt_oss_20b"
        ),
        AiModelSpec(
            id = "qwen38_27b",
            name = "Qwen3.8-27B Abliterated (غول ۲۷ میلیاردی)",
            repoId = "huihui-ai/Huihui-Qwen3.8-27B-abliterated",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۷ میلیاردی (27B)",
            sizeInfo = "حجم ~۵۵ گیگ | مصرف ۱۷ گیگ VRAM (حالت 4-bit)",
            bestFor = "درک عمیق فارسی، نویسندگی خلاقانه و پرامپت‌نویسی حرفه‌ای",
            strengths = "درک بالای کنایه و جزئیات فارسی، کاملاً بدون سانسور، استفاده بهینه از هر دو گرافیک T4 x2",
            usageNotes = "به دلیل حجم ۲۷ میلیاردی، بارگذاری اولیه آن حدود ۲ تا ۳ دقیقه زمان می‌برد اما کیفیت پاسخ‌دهی و درک فارسی آن در سطح مدل‌های تجاری بزرگ است.",
            pipelineKey = "llm_27b"
        ),
        AiModelSpec(
            id = "gemma4_26b",
            name = "Gemma-4 26B-A4B MoE Abliterated",
            repoId = "huihui-ai/Huihui-gemma-4-26B-A4B-it-abliterated",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۶ میلیاردی MoE (۴B فعال)",
            sizeInfo = "حجم ~۵۱ گیگ | مصرف ۱۶ گیگ VRAM (حالت 4-bit)",
            bestFor = "چت طولانی، تحلیل وب و پاسخ‌گویی فوق‌سریع",
            strengths = "معماری ترکیبی (MoE) با سرعت بسیار بالا (~۳۵ توکن/ثانیه) و حافظه متنی ۲۵۶K",
            usageNotes = "هوش یک مدل ۲۶ میلیاردی را با سرعت یک مدل کوچک ارائه می‌دهد؛ برای چت‌های طولانی و ترکیب با جستجوی وب عالی است.",
            pipelineKey = "llm_gemma"
        ),
        AiModelSpec(
            id = "qwen_claude_27b",
            name = "Qwen3.5-27B Claude-4.6 Reasoning",
            repoId = "Jackrong/Qwen3.5-27B-Claude-4.6-Opus-Reasoning-Distilled-v2",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۷ میلیاردی استدلالی (27B)",
            sizeInfo = "حجم ~۵۵ گیگ | مصرف ۱۷ گیگ VRAM (حالت 4-bit)",
            bestFor = "استدلال پیچیده، برنامه‌نویسی و تحلیل دقیق",
            strengths = "تقطیرشده از استدلال Claude 4.6 Opus، دقت بسیار بالا در منطق و کدنویسی",
            usageNotes = "مناسب زمانی که علاوه بر پرامپت‌نویسی، نیاز به تحلیل‌های دقیق و استدلال مرحله‌به‌مرحله در بخش چت دارید.",
            pipelineKey = "llm_reasoning"
        ),

        // ==================== بخش ۲: کار با عکس ====================
        AiModelSpec(
            id = "flux2_klein",
            name = "FLUX.2 [klein] 4B (تولید + ویرایش سریع)",
            repoId = "black-forest-labs/FLUX.2-klein-4B",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۴ میلیاردی نسل جدید (4B)",
            sizeInfo = "حجم ~۲۳ گیگ | مصرف ۱۳ گیگ VRAM",
            bestFor = "تولید عکس فوق‌سریع + ویرایش عکس با دستور متنی",
            strengths = "رندر در ۱۵ تا ۲۵ ثانیه (فقط ۴ تا ۸ مرحله)، پشتیبانی هم‌زمان از ساخت و ویرایش تصویر",
            usageNotes = "در بخش استودیو عکس، تعداد مراحل (Steps) را روی ۴ تا ۸ و CFG را روی ۱.۰ تا ۲.۵ تنظیم کنید تا در کمتر از ۲۰ ثانیه خروجی بگیرید.",
            pipelineKey = "flux2_klein"
        ),
        AiModelSpec(
            id = "z_image_turbo",
            name = "Z-Image-Turbo 6B (واقع‌گرایانه سریع)",
            repoId = "Tongyi-MAI/Z-Image-Turbo",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۶ میلیاردی (6B)",
            sizeInfo = "حجم ~۳۲ گیگ | مصرف ۱۵ گیگ VRAM",
            bestFor = "پرتره‌های فوق‌واقع‌گرایانه و صحنه‌های سینمایی سریع",
            strengths = "کیفیت بافت پوست و نورپردازی بی‌نظیر در فقط ۸ مرحله (حدود ۲۵ ثانیه)",
            usageNotes = "برای بهترین نتیجه، تعداد مراحل (Steps) را روی ۸ یا ۹ بگذارید و از پرامپت‌های انگلیسی توصیفی استفاده کنید.",
            pipelineKey = "z_image_turbo"
        ),
        AiModelSpec(
            id = "flux1_kontext",
            name = "FLUX.1 Kontext 4-bit (ویرایش هوشمند)",
            repoId = "eramth/flux-kontext-4bit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی تخصصی ویرایش (12B)",
            sizeInfo = "حجم ~۱۳.۵ گیگ | مصرف ۱۶ گیگ VRAM",
            bestFor = "تغییر لباس، پس‌زمینه، ژست و نور بدون تغییر چهره اصلی",
            strengths = "حفظ کامل هویت سوژه بدون نیاز به ماسک و قلم‌مو (Inpainting)",
            usageNotes = "در صفحه استودیو عکس وارد تب «ویرایش» شوید، عکس مرجع را آپلود کنید و دستور تغییر را بنویسید (Steps: 20, CFG: 2.5).",
            pipelineKey = "flux1_kontext"
        ),

        // ==================== بخش ۳: تولید ویدئو ====================
        AiModelSpec(
            id = "ltx_video",
            name = "Lightricks LTX-Video (فوق‌سریع)",
            repoId = "Lightricks/LTX-Video",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۲ میلیاردی بهینه (2B)",
            sizeInfo = "حجم ~۱۱ گیگ | مصرف ۱۴ گیگ VRAM",
            bestFor = "ساخت سریع کلیپ‌های کوتاه از روی متن یا عکس",
            strengths = "سریع‌ترین موتور ویدئویی روی کارت‌های T4 (رندر در حدود ۱ دقیقه)",
            usageNotes = "بهترین گزینه برای تست سریع ایده‌های ویدئویی؛ حرکت دوربین و سوژه را در پرامپت واضح توصیف کنید.",
            pipelineKey = "ltx_video"
        ),
        AiModelSpec(
            id = "wan_t2v",
            name = "Wan 2.1 T2V 1.3B (متن به ویدئو روان)",
            repoId = "Wan-AI/Wan2.1-T2V-1.3B-Diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱.۳ میلیاردی (1.3B)",
            sizeInfo = "حجم ~۲۸ گیگ | مصرف ۱۲ گیگ VRAM",
            bestFor = "تبدیل متن به ویدئو با فیزیک حرکت طبیعی و سبک",
            strengths = "مصرف رم بسیار پایین، بدون کرش روی T4 و حرکت‌های نرم و پیوسته",
            usageNotes = "مدت زمان ۳ تا ۵ ثانیه را انتخاب کنید تا ویدئو در حدود ۱.۵ تا ۲ دقیقه با کیفیت پایدار آماده شود.",
            pipelineKey = "wan_t2v"
        ),
        AiModelSpec(
            id = "wan_i2v",
            name = "Wan 2.1 I2V 14B (غول عکس به ویدئو)",
            repoId = "Wan-AI/Wan2.1-I2V-14B-480P-Diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱۴ میلیاردی سینمایی (14B)",
            sizeInfo = "حجم ~۹۰ گیگ | مصرف ۱۲ گیگ VRAM (بهینه‌سازی 4-bit)",
            bestFor = "متحرک‌سازی عکس‌های پرتره و صحنه‌های ساخته شده با FLUX",
            strengths = "بالاترین کیفیت حفظ چهره و جزئیات تصویر اولیه با کوانتیزاسیون هوشمند 4-bit بدون پر شدن RAM",
            usageNotes = "در صفحه استودیو ویدئو وارد تب «عکس به ویدئو» شوید و فریم شروع را انتخاب کنید. رندر حدود ۳.۵ تا ۵ دقیقه زمان می‌برد.",
            pipelineKey = "wan_i2v"
        )
    )

    fun buildPythonScript(selectedModel: AiModelSpec, driveFolderId: String = ""): String {
        val cleanDriveId = driveFolderId.trim()
        val hasDrive = cleanDriveId.isNotEmpty()

        val llmRepo = if (selectedModel.category == GeneratorCategory.TEXT) {
            selectedModel.repoId
        } else {
            "huihui-ai/Huihui-Qwen3-8B-abliterated-v2"
        }

        val mediaLoaderBlock = when (selectedModel.pipelineKey) {
            "flux2_klein" -> """
    from diffusers import Flux2KleinPipeline
    media_pipe = Flux2KleinPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload(gpu_id=0)"""
            "z_image_turbo" -> """
    from diffusers import ZImagePipeline
    media_pipe = ZImagePipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload(gpu_id=0)"""
            "flux1_kontext" -> """
    from diffusers import FluxKontextPipeline
    media_pipe = FluxKontextPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.float16)
    media_pipe.enable_model_cpu_offload(gpu_id=0)"""
            "ltx_video" -> """
    from diffusers import LTXPipeline
    media_pipe = LTXPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload(gpu_id=0)"""
            "wan_t2v" -> """
    from diffusers import WanPipeline
    media_pipe = WanPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload(gpu_id=0)"""
            "wan_i2v" -> """
    from diffusers import WanImageToVideoPipeline
    from diffusers.quantizers import PipelineQuantizationConfig
    quant_config = PipelineQuantizationConfig(
        quant_backend="bitsandbytes_4bit",
        quant_kwargs={"load_in_4bit": True, "bnb_4bit_quant_type": "nf4", "bnb_4bit_compute_dtype": torch.float16},
        components_to_quantize=["transformer"]
    )
    media_pipe = WanImageToVideoPipeline.from_pretrained(MEDIA_SOURCE, quantization_config=quant_config, torch_dtype=torch.float16)
    media_pipe.enable_model_cpu_offload(gpu_id=0)"""
            else -> """
    media_pipe = None"""
        }

        val driveDownloadSnippet = if (hasDrive) {
            val expectedSubfolder = selectedModel.repoId.replace("/", "__")
            val helperLlmSubfolder = "huihui-ai__Huihui-Qwen3-8B-abliterated-v2"
            val helperDownloadBlock = if (selectedModel.category != GeneratorCategory.TEXT) {
                """
HELPER_LLM_DIR = CACHE_DIR + "/$helperLlmSubfolder"
if not os.path.exists(HELPER_LLM_DIR):
    helper_id = find_child_folder_id("$cleanDriveId", "$helperLlmSubfolder")
    if helper_id:
        print("📥 در حال دریافت مترجم پرامپت سریع (Qwen3-8B) از Google Drive...")
        gdown.download_folder(id=helper_id, output=HELPER_LLM_DIR, quiet=True, use_cookies=False)
LLM_SOURCE = HELPER_LLM_DIR if os.path.exists(HELPER_LLM_DIR) else "$llmRepo"
"""
            } else {
                """
LLM_SOURCE = LOCAL_MODEL_DIR
"""
            }

            """
import gdown, requests
from bs4 import BeautifulSoup

CACHE_DIR = "/tmp/models_cache"
os.makedirs(CACHE_DIR, exist_ok=True)
LOCAL_MODEL_DIR = CACHE_DIR + "/$expectedSubfolder"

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
        raise RuntimeError("پوشه '$expectedSubfolder' در این مسیر گوگل درایو پیدا نشد! مطمئن شوید آیدی پوشه اصلی Models_Cache را وارد کرده‌اید.")
    print(f"📥 در حال دانلود مستقیم مدل به /tmp (ID: {target_folder_id})...")
    gdown.download_folder(id=target_folder_id, output=LOCAL_MODEL_DIR, quiet=False, use_cookies=False)

SELECTED_SOURCE = LOCAL_MODEL_DIR
$helperDownloadBlock"""
        } else {
            val fallbackLlm = if (selectedModel.category == GeneratorCategory.TEXT) {
                "LLM_SOURCE = SELECTED_SOURCE"
            } else {
                """LLM_SOURCE = "$llmRepo""""
            }
            """
SELECTED_SOURCE = "${selectedModel.repoId}"
$fallbackLlm"""
        }

        val isTextOnly = selectedModel.category == GeneratorCategory.TEXT
        val mediaSourceLine = if (isTextOnly) "MEDIA_SOURCE = None" else "MEDIA_SOURCE = SELECTED_SOURCE"

        return """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - Kaggle Server
# مدل فعال: ${selectedModel.name} (${selectedModel.paramsBillion})
# تنظیمات Kaggle: Accelerator = GPU T4 x2 | Internet = On
# ============================================================
!pip install -q fastapi uvicorn python-multipart duckduckgo-search pillow gdown beautifulsoup4 accelerate bitsandbytes transformers diffusers sentencepiece protobuf imageio[ffmpeg]
!wget -q https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64 -O cloudflared && chmod +x cloudflared

import os, uuid, time, threading, subprocess, re, gc, torch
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
$driveDownloadSnippet
$mediaSourceLine

# 1. بارگذاری مدل متنی بدون سانسور روی GPU
print("⏳ در حال بارگذاری مدل متنی و مترجم پرامپت بدون سانسور...")
bnb_4bit = BitsAndBytesConfig(load_in_4bit=True, bnb_4bit_compute_dtype=torch.float16, bnb_4bit_quant_type="nf4")
tokenizer = AutoTokenizer.from_pretrained(LLM_SOURCE)
llm_device_map = "auto" if ACTIVE_MODE_KEY.startswith("llm_") else {"": "cuda:1"}
llm_model = AutoModelForCausalLM.from_pretrained(LLM_SOURCE, quantization_config=bnb_4bit, device_map=llm_device_map)
print("✅ مدل متنی بدون سانسور آماده است!")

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

# 2. بارگذاری موتور تصویر یا ویدئو (در صورت انتخاب)
media_pipe = None
def get_media_pipe():
    global media_pipe
    if media_pipe is not None or MEDIA_SOURCE is None:
        return media_pipe
    print(f"⏳ در حال آماده‌سازی موتور {ACTIVE_MODE_KEY}...")$mediaLoaderBlock
    print(f"✅ موتور {ACTIVE_MODE_KEY} آماده شد!")
    return media_pipe

# 3. راه‌اندازی سرور FastAPI منطبق با اپلیکیشن اندروید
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
        JOBS[job_id]["status"] = "running"
        JOBS[job_id]["progress"] = 10
        JOBS[job_id]["message"] = "Loading model on GPU..."
        pipe = get_media_pipe()
        if pipe is None:
            raise RuntimeError("شما کد بخش متن را اجرا کرده‌اید؛ برای ساخت عکس یا ویدئو، کد همان بخش را از صفحه خانه بسازید.")

        w, h = calc_dims(aspect_ratio, max_dim)
        def on_step(p_obj, step_idx, t, kwargs):
            JOBS[job_id]["progress"] = min(95, 15 + int(((step_idx + 1) / max(1, steps)) * 80))
            JOBS[job_id]["message"] = f"Step {step_idx + 1}/{steps}"
            return kwargs

        JOBS[job_id]["progress"] = 15
        if mode == "video":
            from diffusers.utils import export_to_video
            num_frames = min(81, max(17, duration * 16 + 1))
            if ACTIVE_MODE_KEY == "wan_i2v" and ref_path and ref_path.exists():
                init_img = Image.open(ref_path).convert("RGB").resize((832, 480))
                frames = pipe(image=init_img, prompt=prompt, num_frames=num_frames, num_inference_steps=steps, guidance_scale=cfg).frames[0]
            else:
                frames = pipe(prompt=prompt, width=768, height=512, num_frames=num_frames, num_inference_steps=steps, guidance_scale=cfg).frames[0]
            out_file = OUTPUT_DIR / f"{job_id}.mp4"
            export_to_video(frames, str(out_file), fps=16)
            JOBS[job_id]["result_url"] = f"/video/{job_id}"
        else:
            ref_img = Image.open(ref_path).convert("RGB") if (ref_path and ref_path.exists()) else None
            if ACTIVE_MODE_KEY == "flux1_kontext" and ref_img is not None:
                img = pipe(image=ref_img, prompt=prompt, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
            elif ACTIVE_MODE_KEY == "flux2_klein" and ref_img is not None:
                img = pipe(image=ref_img, prompt=prompt, width=w, height=h, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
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

# 4. استارت سرور و دریافت لینک Cloudflare Tunnel
import uvicorn
threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=8000, log_level="warning"), daemon=True).start()
proc = subprocess.Popen(["./cloudflared", "tunnel", "--url", "http://127.0.0.1:8000"], stderr=subprocess.PIPE, text=True)
for line in proc.stderr:
    m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
    if m:
        print("\n" + "="*55)
        print("🚀 لینک سرور آماده است! این آدرس را در اپلیکیشن وارد کنید:")
        print(m.group(0))
        print("="*55 + "\n")
        break
""".trimIndent()
    }

    val FASTAPI_PYTHON_CODE: String
        get() = buildPythonScript(ALL_MODELS.first())
}
