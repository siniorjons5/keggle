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
        // ==================== بخش ۱A: چت و پرامپت پزشکی (CPU رایگان) ====================
        AiModelSpec(
            id = "gemma4_e4b_abliterated_cpu",
            name = "CPU | Gemma 4 E4B Abliterated (سانسور: 0%)",
            repoId = "mradermacher/Huihui-gemma-4-E4B-it-abliterated-GGUF",
            kaggleSlug = "gemma4-e4b-abliterated-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۴.۵ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~3.5 GB | بدون سانسور (0%)",
            bestFor = "ترجمه پرامپت‌های تخصصی پزشکی و چت آزاد بدون محدودیت و بدون مصرف GPU",
            strengths = "موجود در Hugging Face و Private Models کگل",
            usageNotes = "سهمیه ۳۰ ساعته GPU را مصرف نمی‌کند.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "qwen3_8b_cpu",
            name = "CPU | Qwen3-8B Abliterated (سانسور: 0%)",
            repoId = "mradermacher/Huihui-Qwen3-8B-abliterated-v2-GGUF",
            kaggleSlug = "qwen3-8b-abliterated-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~5.0 GB | بدون سانسور (0%)",
            bestFor = "چت فارسی روان، جستجوی وب و نگارش پرامپت‌های دقیق بالینی بدون GPU",
            strengths = "درک عالی زبان محاوره‌ای و اصطلاحات فارسی",
            usageNotes = "مناسب مکالمات طولانی بدون مصرف سهمیه گرافیک.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "llama31_8b_cpu",
            name = "CPU | Llama-3.1-8B Uncensored (سانسور: 0%)",
            repoId = "Orenguteng/Llama-3.1-8B-Lexi-Uncensored-V2-GGUF",
            kaggleSlug = "llama31-8b-uncensored-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~4.9 GB | بدون سانسور (0%)",
            bestFor = "تولید پرامپت‌های انگلیسی بی‌پرده و تشریح دقیق بدون فیلتر اخلاقی",
            strengths = "کاملاً بدون سانسور (0%)",
            usageNotes = "بدون مصرف سهمیه GPU.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "gemma4_e4b_cpu",
            name = "CPU | Gemma 4 E4B Instruct (سانسور: 100%)",
            repoId = "bartowski/google_gemma-4-E4B-it-GGUF",
            kaggleSlug = "gemma4-e4b-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۴.۵ میلیاردی GGUF (CPU رایگان)",
            sizeInfo = "حجم ~3.5 GB | نسخه رسمی با سانسور اصلی (100%)",
            bestFor = "پاسخ‌های منظم، دسته‌بندی متن و کارهای عمومی استاندارد",
            strengths = "نسخه رسمی گوگل با پایداری بالا",
            usageNotes = "دارای فیلترهای ایمنی استاندارد گوگل.",
            pipelineKey = "llm_gguf_cpu"
        ),
        AiModelSpec(
            id = "qwen25_3b_cpu",
            name = "CPU | Qwen2.5-3B Ultra Fast (سانسور: 85%)",
            repoId = "Qwen/Qwen2.5-3B-Instruct-GGUF",
            kaggleSlug = "qwen25-3b-cpu-gguf",
            isCpuOnly = true,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۳ میلیاردی GGUF (فوق‌سریع)",
            sizeInfo = "حجم ~2.1 GB | سریع‌ترین استارت",
            bestFor = "ترجمه سریع پرامپت‌های معمولی روی CPU",
            strengths = "سبک‌ترین و سریع‌ترین مدل متنی",
            usageNotes = "مدل رسمی Qwen با فیلتر استاندارد.",
            pipelineKey = "llm_gguf_cpu"
        ),

        // ==================== بخش ۱B: کدینگ و استدلال سنگین (GPU) ====================
        AiModelSpec(
            id = "qwen35_27b",
            name = "GPU | Qwen3.5-27B Abliterated (سانسور: 0%)",
            repoId = "huihui-ai/Huihui-Qwen3.5-27B-abliterated",
            kaggleSlug = "qwen35-27b-abliterated",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۷ میلیاردی (GPU T4 x2)",
            sizeInfo = "مصرف ۱۷ گیگ VRAM | بدون سانسور (0%)",
            bestFor = "برنامه‌نویسی پیچیده، تحلیل‌های تخصصی پزشکی و پرامپت‌نویسی سینمایی بدون محدودیت",
            strengths = "نسل جدید Qwen 3.5 بدون سانسور با قدرت دو کارت گرافیک T4",
            usageNotes = "شتاب‌دهنده را روی GPU T4 x2 بگذارید.",
            pipelineKey = "llm_qwen35_27b"
        ),
        AiModelSpec(
            id = "mistral_nemo_heretic_12b",
            name = "GPU | Mistral-Nemo 12B Heretic (سانسور: 0%)",
            repoId = "DavidAU/Mistral-Nemo-2407-12B-Thinking-Claude-Gemini-GPT5.2-Uncensored-HERETIC",
            kaggleSlug = "mistral-nemo-12b-heretic",
            isCpuOnly = false,
            category = GeneratorCategory.TEXT,
            paramsBillion = "۱۲.۲ میلیاردی (GPU T4)",
            sizeInfo = "مصرف ۸ گیگ VRAM | بدون سانسور (0%)",
            bestFor = "کدنویسی سریع، پرامپت‌نویسی بی‌پرده و استدلال بدون سانسور",
            strengths = "قابل اجرا هم روی Colab T4 و هم Kaggle T4 x2",
            usageNotes = "بدون سانسور (0%).",
            pipelineKey = "llm_heretic_12b"
        ),

        // ==================== بخش ۲: کار با عکس - تولید و ویرایش (GPU) ====================
        AiModelSpec(
            id = "flux1_dev_full",
            name = "FLUX.1 [dev] NF4 + Uncensored LoRA (سانسور: 5%)",
            repoId = "diffusers/FLUX.1-dev-bnb-4bit",
            kaggleSlug = "flux1-dev-nf4",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی + آداپتور بدون سانسور (وزن 1.15)",
            sizeInfo = "توزیع بهینه VRAM | تقریباً بدون سانسور (5%)",
            bestFor = "تصاویر فوق‌واقع‌گرایانه پزشکی، بافت پوست و جراحی با اتصال خودکار LoRA بدون سانسور",
            strengths = "بهترین گزینه برای رندرهای بالینی بی‌پرده با بالاترین دقت آناتومیک",
            usageNotes = "Steps: 22-28 و CFG: 3.5 | LoRA با وزن 1.15 خودکار متصل می‌شود.",
            pipelineKey = "flux1_dev_full"
        ),
        AiModelSpec(
            id = "flux1_dev_lora_patched",
            name = "FLUX.1 [dev] NF4 + Custom LoRA (تست‌شده روی T4x2)",
            repoId = "camenduru/FLUX.1-dev-diffusers",
            kaggleSlug = "flux1-dev-nf4",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی NF4 + LoRA شخصی (وزن 1.15)",
            sizeInfo = "دانلود خودکار FLUX + اتصال LoRA از /kaggle/input",
            bestFor = "نسخه کاملاً تست‌شده در کگل با توزیع دوکارت (Transformer+CLIP روی cuda:0 و T5+VAE روی cuda:1)",
            strengths = "کد جداگانه و پایدار بدون کرش c10::Half یا تداخل دو کارت گرافیک",
            usageNotes = "Steps: 28 و CFG: 4.0 | فایل LoRA (.safetensors) را خودتان در Input کگل اضافه کنید.",
            pipelineKey = "flux1_dev_lora_patched"
        ),
        AiModelSpec(
            id = "realvis_xl_v5",
            name = "RealVisXL V5.0 Realism (سانسور: 15%)",
            repoId = "SG161222/RealVisXL_V5.0",
            kaggleSlug = "realvis-xl-v5",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "معماری SDXL + VAE اصلاح‌شده",
            sizeInfo = "حجم ~6.9 GB | پایدارترین مدل رئال (سانسور: 15%)",
            bestFor = "عکس‌های مستند پزشکی، پرسنل درمان، بافت طبیعی پوست و تجهیزات بیمارستانی بدون کرش RAM",
            strengths = "مجهز به سمپلر DPM++ 2M SDE Karras و sdxl-vae-fp16-fix",
            usageNotes = "Steps: 30-32 و CFG: 4.5 | بسیار پایدار در Colab و Kaggle.",
            pipelineKey = "realvis_xl_v5"
        ),
        AiModelSpec(
            id = "juggernaut_xl_v9",
            name = "Juggernaut XL v9 (سانسور: 20%)",
            repoId = "RunDiffusion/Juggernaut-XL-v9",
            kaggleSlug = "juggernaut-xl-v9",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "معماری SDXL + VAE اصلاح‌شده",
            sizeInfo = "حجم ~6.9 GB | سانسور پایین (20%)",
            bestFor = "ضایعات پوستی، پانسمان، پرتره پرستار و نورپردازی طبیعی بیمارستانی",
            strengths = "جزئیات بالای بافت و رنگ طبیعی با مصرف کم حافظه",
            usageNotes = "Steps: 26 و CFG: 5.0.",
            pipelineKey = "juggernaut_xl_v9"
        ),
        AiModelSpec(
            id = "epicrealism_xl",
            name = "epiCRealism XL (سانسور: 20%)",
            repoId = "stablediffusionapi/epicrealism-xl",
            kaggleSlug = "epicrealism-xl",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "معماری SDXL واقع‌گرا",
            sizeInfo = "حجم ~6.9 GB | سانسور پایین (20%)",
            bestFor = "عکاسی ماکرو و مستند از بافت بدن و چهره واقعی بدون حالت پلاستیکی",
            strengths = "فوکوس ویژه روی بافت واقعی پوست و آناتومی",
            usageNotes = "Steps: 25 و CFG: 4.5.",
            pipelineKey = "epicrealism_xl"
        ),
        AiModelSpec(
            id = "omnigen_edit_new",
            name = "OmniGen v1 Smart Editor (سانسور: 20%)",
            repoId = "Shitao/OmniGen-v1",
            kaggleSlug = "omnigen-v1-edit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "موتور یکپارچه ویرایش دستوری",
            sizeInfo = "پشتیبانی تا 1024px | سانسور پایین (20%)",
            bestFor = "ویرایش تصاویر پزشکی و تغییر پوشش یا محیط با دستور متنی و حفظ دقیق جزئیات",
            strengths = "بدون نیاز به ماسک و بدون فیلتر محدودکننده",
            usageNotes = "در تب «ویرایش» عکس مرجع را بدهید | Steps: 30-35 و CFG: 2.5.",
            pipelineKey = "omnigen_edit_new"
        ),
        AiModelSpec(
            id = "flux1_kontext_edit",
            name = "FLUX.1-Kontext / Img2Img + LoRA (سانسور: 15%)",
            repoId = "black-forest-labs/FLUX.1-Kontext-dev",
            kaggleSlug = "flux-1-kontext-dev-diffusers",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی ۴-بیتی + LoRA (تخصصی ویرایش)",
            sizeInfo = "کوانتایز NF4 روی T4 x2 | سانسور پایین (15%)",
            bestFor = "ویرایش حرفه‌ای عکس مرجع و تغییر جزئیات با حفظ ساختار اصلی و اتصال خودکار LoRA",
            strengths = "تشخیص خودکار Kontext یا Img2Img + پشتیبانی از flux-uncensored-lora",
            usageNotes = "برای بهترین نتیجه از فضای شخصی کگل لود کنید | CFG: 2.5.",
            pipelineKey = "flux1_kontext_edit"
        ),
        AiModelSpec(
            id = "proteus_v04",
            name = "Proteus V0.4 Detail (سانسور: 25%)",
            repoId = "dataautogpt3/ProteusV0.4",
            kaggleSlug = "proteus-v04",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "معماری SDXL ارتقایافته",
            sizeInfo = "حجم ~6.9 GB | سانسور: 25%",
            bestFor = "تصاویر آموزشی و آناتومیک با جزئیات ظریف و کنتراست بالا",
            strengths = "مجهز به سمپلر SDE DPM++ 2M Karras برای افزایش بافت",
            usageNotes = "حتماً Steps را روی 35 و CFG را روی 5.0 بگذارید.",
            pipelineKey = "proteus_v04"
        ),
        AiModelSpec(
            id = "kolors_new",
            name = "Kwai-Kolors 4-Bit NF4 (سانسور: 60%)",
            repoId = "Kwai-Kolors/Kolors-diffusers",
            kaggleSlug = "kwai-kolors-fp16",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "کوانتایز ۴-بیتی ChatGLM",
            sizeInfo = "ضد-کرش VRAM/RAM | سانسور متوسط (60%)",
            bestFor = "اجرای دقیق پرامپت‌های بسیار طولانی و پرتره‌های استودیویی با کیفیت بالا",
            strengths = "کوانتایز ۴-بیتی انکودر متنی بدون پر شدن RAM",
            usageNotes = "Steps: 28 و CFG: 5.0.",
            pipelineKey = "kolors_new"
        ),
        AiModelSpec(
            id = "sdxl_lightning_new",
            name = "SDXL-Lightning 4-Step (سانسور: 70%)",
            repoId = "ByteDance/SDXL-Lightning",
            kaggleSlug = "sdxl-lightning-4step",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "نسخه ۴ مرحله‌ای (SDXL)",
            sizeInfo = "رندر زیر ۱۰ ثانیه | سانسور: 70%",
            bestFor = "پیش‌نمایش سریع ایده‌ها در فقط ۴ مرحله",
            strengths = "سریع‌ترین موتور تولید عکس",
            usageNotes = "Steps را روی 4 و CFG را روی 0.0 بگذارید.",
            pipelineKey = "sdxl_lightning_new"
        ),
        AiModelSpec(
            id = "playground_v25_new",
            name = "Playground v2.5 Aesthetic (سانسور: 85%)",
            repoId = "playgroundai/playground-v2.5-1024px-aesthetic",
            kaggleSlug = "playground-v25-aesthetic",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "مدل زیبایی‌شناختی (SDXL)",
            sizeInfo = "حجم ~6.9 GB | سانسور بالا (85%)",
            bestFor = "تصاویر گرافیکی تمیز، اینفوگرافیک و چهره‌های استودیویی غیرپزشکی",
            strengths = "کیفیت رنگ و نور استودیویی",
            usageNotes = "Steps: 25-30 و CFG: 3.0.",
            pipelineKey = "playground_v25_new"
        ),

        // ==================== بخش ۳: تولید ویدئو (GPU) ====================
        AiModelSpec(
            id = "ltx_video_2b",
            name = "LTX-Video 2B (سانسور: 30%)",
            repoId = "Lightricks/LTX-Video",
            kaggleSlug = "ltx-video-2b",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۲ میلیاردی فوق‌سریع (2B)",
            sizeInfo = "حجم ~7.8 GB | سانسور پایین (30%)",
            bestFor = "تولید سریع ویدئوهای آموزشی و متحرک‌سازی تصویر با کمترین محدودیت",
            strengths = "پشتیبانی از متن به ویدئو و عکس به ویدئو",
            usageNotes = "اجرا روی GPU.",
            pipelineKey = "ltx_video_2b"
        ),
        AiModelSpec(
            id = "wan_t2v_1_3b",
            name = "Wan 2.1 T2V 1.3B (سانسور: 50%)",
            repoId = "Wan-AI/Wan2.1-T2V-1.3B-Diffusers",
            kaggleSlug = "wan21-1-3b-diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱.۳ میلیاردی (1.3B)",
            sizeInfo = "حجم ~8.2 GB | مصرف ~۱۰ گیگ VRAM | سانسور: 50%",
            bestFor = "ساخت ویدئو از متن با فیزیک طبیعی و حجم سبک",
            strengths = "مخصوص کارت‌های ۱۶ گیگابایتی مثل T4",
            usageNotes = "مدت ۳ تا ۵ ثانیه توصیه می‌شود.",
            pipelineKey = "wan_t2v"
        ),
        AiModelSpec(
            id = "cogvideox_15_i2v",
            name = "CogVideoX1.5-5B I2V (سانسور: 65%)",
            repoId = "THUDM/CogVideoX1.5-5B-I2V",
            kaggleSlug = "cogvideox-15-5b-i2v",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۵ میلیاردی نسل ۱.۵ (5B)",
            sizeInfo = "بهینه‌سازی Sequential Offload | سانسور: 65%",
            bestFor = "تبدیل عکس به ویدئو با حفظ بالای جزئیات فریم شروع",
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
        🚀 سرور {ENV_LABEL} — $safeTitle ($computeMode) روی پورت {PORT} آماده اتصال است!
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

        if (selectedModel.pipelineKey == "flux1_dev_lora_patched") {
            val useLocalFirst = loadSource == ModelLoadSource.KAGGLE_PRIVATE
            return """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - FLUX.1 [dev] NF4 + Custom LoRA Server
# مدل: $effectiveDisplayName ($computeLabel)
# دانلود خودکار FLUX + اتصال خودکار فایل LoRA شخصی از /kaggle/input
# ============================================================
import os, sys, gc, glob, time, uuid, types, ctypes, socket, re, json, threading, subprocess
from pathlib import Path
from typing import Optional, List

IS_KAGGLE = os.path.exists("/kaggle/working")
BASE_WORK_DIR = "/kaggle/working" if IS_KAGGLE else "/content"
ENV_LABEL = "Kaggle" if IS_KAGGLE else "Google Colab"

os.environ["TMPDIR"] = f"{BASE_WORK_DIR}/tmp_sys"
os.environ["PYTORCH_CUDA_ALLOC_CONF"] = "expandable_segments:True"
os.makedirs(f"{BASE_WORK_DIR}/tmp_sys", exist_ok=True)
OUTPUT_DIR = Path(f"{BASE_WORK_DIR}/outputs")
INPUT_DIR = Path(f"{BASE_WORK_DIR}/inputs")
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
INPUT_DIR.mkdir(parents=True, exist_ok=True)

def free_system_memory():
    gc.collect()
    try:
        import torch
        if torch.cuda.is_available():
            for i in range(torch.cuda.device_count()):
                with torch.cuda.device(i):
                    torch.cuda.empty_cache()
                    torch.cuda.ipc_collect()
    except Exception:
        pass
    try:
        ctypes.CDLL("libc.so.6").malloc_trim(0)
    except Exception:
        pass

for pkg in ["fastapi", "uvicorn", "python-multipart", "pillow", "bitsandbytes", "accelerate", "transformers", "diffusers", "sentencepiece", "protobuf", "peft"]:
    mod_name = pkg.split("[")[0].replace("-", "_")
    try:
        __import__(mod_name)
    except ImportError:
        subprocess.run([sys.executable, "-m", "pip", "install", "-q", pkg], check=False)

if not os.path.exists("cloudflared"):
    subprocess.run(["wget", "-q", "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64", "-O", "cloudflared"], check=False)
    subprocess.run(["chmod", "+x", "cloudflared"], check=False)

import torch
from PIL import Image
from fastapi import FastAPI, UploadFile, File, Form, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
from pydantic import BaseModel
from transformers import BitsAndBytesConfig, T5EncoderModel
from diffusers import FluxPipeline, FluxTransformer2DModel
import uvicorn

if not torch.cuda.is_available():
    raise RuntimeError("❌ GPU فعال نیست! در پنل سمت راست Kaggle گزینه Accelerator -> GPU T4 x2 را انتخاب کنید.")

# ۱. دانلود مستقیم FLUX (یا بررسی فضای شخصی فقط در صورت انتخاب کاربر)
BASE_OPEN_REPO = "$effectiveRepoId"
DEFAULT_LORA_PATH = "/kaggle/input/datasets/hamedvhb/flux-uncensored-lora/flux_lustly-ai_v1.safetensors"
PREFER_LOCAL_NF4 = ${if (useLocalFirst) "True" else "False"}

local_dirs = sorted(glob.glob("/kaggle/input/models/hamedvhb/flux1-dev-nf4/pytorch/default/*"))
LOCAL_NF4_DIR = local_dirs[0] if local_dirs else None

t0 = time.time()
free_system_memory()
second_gpu = "cuda:1" if torch.cuda.device_count() >= 2 else "cuda:0"

if PREFER_LOCAL_NF4 and LOCAL_NF4_DIR and os.path.exists(os.path.join(LOCAL_NF4_DIR, "transformer")):
    print(f"⚡ بارگذاری آفلاین FLUX.1-dev (NF4) از فضای شخصی: {LOCAL_NF4_DIR}...", flush=True)
    transformer = FluxTransformer2DModel.from_pretrained(
        LOCAL_NF4_DIR,
        subfolder="transformer",
        torch_dtype=torch.float16,
        device_map={"": "cuda:0"},
        local_files_only=True,
        low_cpu_mem_usage=True
    )
    free_system_memory()

    text_encoder_2 = T5EncoderModel.from_pretrained(
        LOCAL_NF4_DIR,
        subfolder="text_encoder_2",
        torch_dtype=torch.float16,
        device_map={"": second_gpu},
        local_files_only=True,
        low_cpu_mem_usage=True
    )
else:
    print(f"⬇️ در حال دانلود و کوانتایز ۴-بیتی FLUX از {BASE_OPEN_REPO}...", flush=True)
    nf4_cfg = BitsAndBytesConfig(
        load_in_4bit=True,
        bnb_4bit_quant_type="nf4",
        bnb_4bit_compute_dtype=torch.float16
    )
    transformer = FluxTransformer2DModel.from_pretrained(
        BASE_OPEN_REPO,
        subfolder="transformer",
        quantization_config=nf4_cfg,
        torch_dtype=torch.float16,
        device_map={"": "cuda:0"},
        low_cpu_mem_usage=True
    )
    free_system_memory()

    text_encoder_2 = T5EncoderModel.from_pretrained(
        BASE_OPEN_REPO,
        subfolder="text_encoder_2",
        quantization_config=nf4_cfg,
        torch_dtype=torch.float16,
        device_map={"": second_gpu},
        low_cpu_mem_usage=True
    )

free_system_memory()

# ۲. ساخت پایپ‌لاین تولید مستقیم تصویر (Txt2Img)
pipe = FluxPipeline.from_pretrained(
    BASE_OPEN_REPO,
    transformer=transformer,
    text_encoder_2=text_encoder_2,
    torch_dtype=torch.float16,
    low_cpu_mem_usage=True
)

pipe.text_encoder.to(device="cuda:0", dtype=torch.float16)

# ۳. انتقال VAE به cuda:1 و پچ کردن آن برای جلوگیری از تداخل GPUها
pipe.vae.to(device=second_gpu, dtype=torch.float16)
if hasattr(pipe, "enable_vae_slicing"):
    pipe.enable_vae_slicing()
if hasattr(pipe, "enable_vae_tiling"):
    pipe.enable_vae_tiling()

if second_gpu == "cuda:1" and not getattr(pipe.vae, "_dual_gpu_patched", False):
    _orig_decode = pipe.vae.decode
    def _patched_decode(self, z, *args, **kwargs):
        out = _orig_decode(z.to(device="cuda:1", dtype=torch.float16), *args, **kwargs)
        if hasattr(out, "sample"):
            out.sample = out.sample.to("cuda:0")
            return out
        if isinstance(out, tuple):
            return (out[0].to("cuda:0"),) + out[1:]
        return out.to("cuda:0")
    pipe.vae.decode = types.MethodType(_patched_decode, pipe.vae)
    pipe.vae._dual_gpu_patched = True

# ۴. اتصال خودکار LoRA شخصی کاربر از /kaggle/input
lora_path = DEFAULT_LORA_PATH if os.path.exists(DEFAULT_LORA_PATH) else None
if not lora_path:
    found = sorted([f for f in glob.glob("/kaggle/input/**/*.safetensors", recursive=True) if "flux1-dev-nf4" not in f])
    lora_path = found[0] if found else None

if lora_path:
    print(f"🔥 در حال اتصال LoRA شخصی: {os.path.basename(lora_path)}...", flush=True)
    pipe.load_lora_weights(lora_path, adapter_name="uncensored")
    pipe.set_adapters(["uncensored"], adapter_weights=[1.15])
else:
    print("⚠️ فایل LoRA در /kaggle/input پیدا نشد؛ مدل بدون LoRA اجرا می‌شود.", flush=True)

# ۵. رفع قطعی خطای Input type (c10::Half) and bias type (float) بدون دست‌زدن به وزن‌های ۴-بیتی
def _is_quantized_param(param) -> bool:
    cls_name = type(param).__name__
    return any(k in cls_name for k in ("4bit", "8bit", "Params4bit", "Int8Params")) or getattr(param, "bnb_quantized", False) or hasattr(param, "quant_state")

with torch.no_grad():
    for name, param in pipe.transformer.named_parameters():
        if not _is_quantized_param(param) and param.device.type != "meta" and param.is_floating_point() and param.dtype == torch.float32:
            param.data = param.data.to(torch.float16)
    for name, buf in pipe.transformer.named_buffers():
        if buf.device.type != "meta" and buf.is_floating_point() and buf.dtype == torch.float32:
            buf.data = buf.data.to(torch.float16)
pipe.vae.to(dtype=torch.float16)
pipe.text_encoder.to(dtype=torch.float16)

free_system_memory()
gpu1_mem = torch.cuda.memory_allocated(1)/(1024**3) if torch.cuda.device_count() >= 2 else 0.0
print(f"✅ آماده شد ({round(time.time() - t0, 1)} ثانیه) | GPU 0: {torch.cuda.memory_allocated(0)/(1024**3):.2f} GiB | GPU 1: {gpu1_mem:.2f} GiB", flush=True)

app = FastAPI(title="Mobile AI Studio FLUX + Custom LoRA Backend")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])
JOBS = {}
GPU_LOCK = threading.Lock()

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
    lora_label = os.path.basename(lora_path) if lora_path else "بدون LoRA"
    return {
        "status": "ok",
        "gpu": f"{ENV_LABEL} T4 x{torch.cuda.device_count()} | FLUX + {lora_label}",
        "vram": "30GB VRAM" if torch.cuda.device_count() >= 2 else "15GB VRAM",
        "ram": "30GB RAM" if IS_KAGGLE else "12.7GB RAM",
        "outputs_count": len(list(OUTPUT_DIR.glob("*")))
    }

@app.post("/chat")
def chat(req: ChatRequest):
    return {"reply": "⚠️ این نوت‌بوک اختصاصیِ FLUX + LoRA است. یک سرور متن انتخاب کنید.", "web_search_used": False, "sources": []}

@app.post("/extract-memory")
def extract_memory(req: ExtractMemoryRequest):
    return {"category": "rules", "edited_fact": req.text.strip()}

@app.post("/translate-prompt")
def translate_prompt(req: TranslateRequest):
    return {"prompt": req.prompt, "target": req.target}

def calc_dims(aspect_ratio: str, max_dim: int):
    ratios = {"1:1": (1, 1), "9:16": (9, 16), "16:9": (16, 9), "4:5": (4, 5), "3:4": (3, 4)}
    rw, rh = ratios.get(aspect_ratio, (9, 16))
    if rw >= rh:
        return max(256, max_dim), max(256, int((max_dim * rh / rw) // 16 * 16))
    return max(256, int((max_dim * rw / rh) // 16 * 16)), max(256, max_dim)

def _run_job(job_id: str, prompt: str, max_dim: int, steps: int, cfg: float, aspect_ratio: str, lora_scale: float = 1.15, seed: int = -1):
    with GPU_LOCK:
        try:
            free_system_memory()
            JOBS[job_id]["status"] = "running"
            JOBS[job_id]["progress"] = 10
            JOBS[job_id]["message"] = "Preparing FLUX..."

            w, h = calc_dims(aspect_ratio, max_dim)
            scale_val = round(float(lora_scale), 2)
            if lora_path:
                pipe.set_adapters(["uncensored"], adapter_weights=[scale_val])

            seed_val = int(seed)
            if seed_val < 0:
                seed_val = int(torch.randint(0, 2**31 - 1, (1,)).item())
            generator = torch.Generator(device="cuda:0").manual_seed(seed_val)

            total_steps = max(1, int(steps))
            def on_step(p_obj, step_idx, t, kwargs):
                JOBS[job_id]["progress"] = min(95, 15 + int(((step_idx + 1) / total_steps) * 80))
                JOBS[job_id]["message"] = f"Step {step_idx + 1}/{total_steps}"
                return kwargs

            print(f"⏳ تولید تصویر ({w}x{h}) | LoRA={scale_val} | Steps={total_steps} | CFG={cfg} | Seed={seed_val}...", flush=True)
            t_gen = time.time()
            JOBS[job_id]["progress"] = 15

            with torch.inference_mode():
                img = pipe(
                    prompt=prompt.strip(),
                    width=w,
                    height=h,
                    num_inference_steps=total_steps,
                    guidance_scale=float(cfg),
                    max_sequence_length=512,
                    generator=generator,
                    callback_on_step_end=on_step,
                    joint_attention_kwargs={"scale": scale_val} if lora_path else None
                ).images[0]

            out_file = OUTPUT_DIR / f"{job_id}.png"
            img.save(out_file)
            del img
            free_system_memory()

            print(f"✅ ساخته شد در {round(time.time() - t_gen, 1)} ثانیه | Seed={seed_val} | فایل={out_file.name}", flush=True)
            JOBS[job_id]["status"] = "completed"
            JOBS[job_id]["progress"] = 100
            JOBS[job_id]["output_file"] = out_file.name
            JOBS[job_id]["result_url"] = f"/image/{job_id}"
            JOBS[job_id]["message"] = f"Completed (Seed: {seed_val})"
        except Exception as exc:
            free_system_memory()
            print(f"❌ خطا در تولید تصویر: {exc}", flush=True)
            JOBS[job_id]["status"] = "failed"
            JOBS[job_id]["error"] = str(exc)

@app.post("/start")
async def start_job(
    mode: str = Form("generate"),
    prompt: str = Form(...),
    max_dim: int = Form(1024),
    steps: int = Form(28),
    cfg: float = Form(4.0),
    duration: int = Form(5),
    aspect_ratio: str = Form("9:16"),
    lora_scale: float = Form(1.15),
    seed: int = Form(-1),
    image: Optional[UploadFile] = File(None)
):
    job_id = uuid.uuid4().hex[:10]
    JOBS[job_id] = {"job_id": job_id, "mode": "generate", "status": "queued", "progress": 5, "message": "Queued on GPU"}
    threading.Thread(
        target=_run_job,
        args=(job_id, prompt, max_dim, steps, cfg, aspect_ratio, lora_scale, seed),
        daemon=True
    ).start()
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
        if not IS_KAGGLE:
            try:
                from google.colab import runtime
                runtime.unassign()
                return
            except Exception:
                pass
        os._exit(0)
    threading.Thread(target=_kill, daemon=True).start()
    return {"status": "shutting_down"}

def get_free_port(start_port=8000):
    for p in range(start_port, start_port + 20):
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            if s.connect_ex(("127.0.0.1", p)) != 0:
                return p
    return 8080

PORT = get_free_port(8000)
subprocess.run(["pkill", "-f", "cloudflared"], check=False)
threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=PORT, log_level="warning"), daemon=True).start()
time.sleep(1.5)

proc = subprocess.Popen(
    ["./cloudflared", "tunnel", "--url", f"http://127.0.0.1:{PORT}"],
    stdout=subprocess.PIPE,
    stderr=subprocess.STDOUT,
    text=True,
    bufsize=1
)
for line in proc.stdout:
    m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
    if m:
        tunnel_url = m.group(0)
        print(f"\n🚀 لینک سرور آماده است: {tunnel_url}\n", flush=True)
${copyUiSnippet.prependIndent("        ")}
        break
threading.Thread(target=lambda: [None for _ in proc.stdout], daemon=True).start()
proc.wait()
""".trimIndent()
        }

        if (isCpuGguf) {
            val ggufResolveBlock = if (loadSource == ModelLoadSource.HUGGINGFACE_DOWNLOAD) {
                """
from huggingface_hub import HfApi, hf_hub_download
HF_REPO = "$effectiveRepoId"
print(f"⬇️ در حال جستجو و دانلود سریع GGUF از Hugging Face: {HF_REPO}...", flush=True)
api = HfApi()
repo_files = api.list_repo_files(HF_REPO)
gguf_candidates = [f for f in repo_files if f.lower().endswith(".gguf")]
if not gguf_candidates:
    raise FileNotFoundError(f"❌ هیچ فایل .gguf در مخزن {HF_REPO} پیدا نشد.")
preferred = [f for f in gguf_candidates if any(q in f.upper() for q in ["Q4_K_M", "Q4_K_S", "Q5_K_M", "Q4_0"])]
target_filename = preferred[0] if preferred else gguf_candidates[0]
print(f"📦 در حال دانلود فایل: {target_filename}", flush=True)
GGUF_FILE_PATH = hf_hub_download(repo_id=HF_REPO, filename=target_filename, local_dir=f"{BASE_WORK_DIR}/hf_models")
""".trimIndent()
            } else {
                """
import kagglehub
search_roots = ["/kaggle/input", "/content"]
try:
    mounted_dir = kagglehub.model_download("$kaggleHandle")
    if mounted_dir:
        search_roots.insert(0, mounted_dir)
except Exception as e:
    print(f"⚠️ بررسی مسیرهای محلی ({e})")

gguf_files = []
for sp in search_roots:
    if os.path.exists(sp):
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
# استودیو هوشمند همراه (Mobile AI Studio) - Auto Kaggle/Colab GGUF Server
# مدل: $effectiveDisplayName ($computeLabel)
# ============================================================
import os, sys, time, threading, subprocess, re, json, socket
from typing import Optional, List

IS_KAGGLE = os.path.exists("/kaggle/working")
BASE_WORK_DIR = "/kaggle/working" if IS_KAGGLE else "/content"
ENV_LABEL = "Kaggle" if IS_KAGGLE else "Google Colab"

$llamaInstallCmd
subprocess.run([sys.executable, "-m", "pip", "install", "-q", "fastapi", "uvicorn", "duckduckgo-search", "huggingface_hub", "kagglehub"], check=False)
if not os.path.exists("cloudflared"):
    subprocess.run(["wget", "-q", "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64", "-O", "cloudflared"], check=False)
    subprocess.run(["chmod", "+x", "cloudflared"], check=False)

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from llama_cpp import Llama
import uvicorn

$ggufResolveBlock
print(f"⚡ بارگذاری مدل متنی در {ENV_LABEL} از مسیر: {GGUF_FILE_PATH}", flush=True)

llm = Llama(
    model_path=GGUF_FILE_PATH,
    n_ctx=4096,
    n_threads=os.cpu_count() or 4,
    n_gpu_layers=${if (useGpu) "-1" else "0"},
    verbose=False
)
print("✅ سرور متنی آماده است!", flush=True)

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
        "gpu": f"{ENV_LABEL} $computeLabel | $effectiveDisplayName",
        "vram": "${if (useGpu) "GPU VRAM" else "0GB (CPU Mode)"}",
        "ram": "30GB RAM" if IS_KAGGLE else "12.7GB RAM",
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
        if not IS_KAGGLE:
            try:
                from google.colab import runtime
                runtime.unassign()
                return
            except Exception:
                pass
        os._exit(0)
    threading.Thread(target=_kill, daemon=True).start()
    return {"status": "shutting_down"}

def get_free_port(start_port=8000):
    for p in range(start_port, start_port + 20):
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            if s.connect_ex(("127.0.0.1", p)) != 0:
                return p
    return 8080

PORT = get_free_port(8000)
subprocess.run(["pkill", "-f", "cloudflared"], check=False)
threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=PORT, log_level="warning"), daemon=True).start()
time.sleep(1.5)

proc = subprocess.Popen(
    ["./cloudflared", "tunnel", "--url", f"http://127.0.0.1:{PORT}"],
    stdout=subprocess.PIPE,
    stderr=subprocess.STDOUT,
    text=True,
    bufsize=1
)
for line in proc.stdout:
    m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
    if m:
        tunnel_url = m.group(0)
        print(f"\n🚀 لینک سرور آماده است: {tunnel_url}\n", flush=True)
${copyUiSnippet.prependIndent("        ")}
        break
threading.Thread(target=lambda: [None for _ in proc.stdout], daemon=True).start()
proc.wait()
""".trimIndent()
        }

        val mediaLoaderBlock = when (selectedModel.pipelineKey) {
            "flux1_dev_full" -> """
    from diffusers import FluxPipeline, FluxTransformer2DModel
    from transformers import BitsAndBytesConfig, T5EncoderModel

    log_mem("قبل از لود FLUX")
    quant_config = BitsAndBytesConfig(
        load_in_4bit=True,
        bnb_4bit_quant_type="nf4",
        bnb_4bit_compute_dtype=torch.float16
    )
    gpu_count = torch.cuda.device_count()
    force_single_gpu = os.environ.get("FLUX_SINGLE_GPU") == "1"
    use_dual_gpu = (gpu_count >= 2) and (not force_single_gpu)
    enc_dev = "cuda:1" if use_dual_gpu else "cuda:0"
    media_pipe = None
    transformer = None
    text_encoder_2 = None
    dual_gpu_ready = False

    if use_dual_gpu:
        try:
            t_kwargs = dict(
                subfolder="transformer",
                torch_dtype=torch.float16,
                device_map={"": "cuda:0"},
                low_cpu_mem_usage=True,
                local_files_only=(LOAD_IS_LOCAL)
            )
            if not _subfolder_is_prequantized(MEDIA_SOURCE, "transformer"):
                t_kwargs["quantization_config"] = quant_config
            transformer = FluxTransformer2DModel.from_pretrained(MEDIA_SOURCE, **t_kwargs)
            free_system_memory()
            log_mem("بعد از لود Transformer")

            te2_kwargs = dict(
                subfolder="text_encoder_2",
                torch_dtype=torch.float16,
                device_map={"": enc_dev},
                low_cpu_mem_usage=True,
                local_files_only=(LOAD_IS_LOCAL)
            )
            if not _subfolder_is_prequantized(MEDIA_SOURCE, "text_encoder_2"):
                te2_kwargs["quantization_config"] = quant_config
            text_encoder_2 = T5EncoderModel.from_pretrained(MEDIA_SOURCE, **te2_kwargs)
            free_system_memory()
            log_mem("بعد از لود T5")

            media_pipe = FluxPipeline.from_pretrained(
                MEDIA_SOURCE,
                transformer=transformer,
                text_encoder_2=text_encoder_2,
                torch_dtype=torch.float16,
                low_cpu_mem_usage=True,
                local_files_only=(LOAD_IS_LOCAL)
            )
            dual_gpu_ready = True
        except Exception as e:
            print(f"⚠️ بارگذاری چندگانه روی ۲ GPU ناموفق بود، تلاش با حالت تک‌کارت (enable_model_cpu_offload): {e}", flush=True)
            media_pipe = None
            del transformer, text_encoder_2
            transformer = None
            text_encoder_2 = None
            free_system_memory()

    if media_pipe is None:
        try:
            media_pipe = FluxPipeline.from_pretrained(
                MEDIA_SOURCE,
                torch_dtype=torch.float16,
                low_cpu_mem_usage=True,
                local_files_only=(LOAD_IS_LOCAL)
            )
        except (OSError, FileNotFoundError) as e:
            if not LOAD_IS_LOCAL:
                raise
            print(f"⚠️ فایل محلی کامل نبود، دانلود از مخزن اصلی: {e}", flush=True)
            media_pipe = FluxPipeline.from_pretrained(
                MEDIA_SOURCE,
                torch_dtype=torch.float16,
                low_cpu_mem_usage=True
            )
        try:
            media_pipe.enable_model_cpu_offload()
        except Exception:
            media_pipe.enable_sequential_cpu_offload()

    flux_dtype = detect_flux_dtype(media_pipe, default_dtype=torch.float16)
    FLUX_COMPUTE_DTYPE = flux_dtype
    unify_pipeline_dtype(media_pipe, flux_dtype)
    if dual_gpu_ready:
        if getattr(media_pipe, "vae", None) is not None and not is_bnb_quantized(media_pipe.vae):
            media_pipe.vae.to(device="cuda:0", dtype=flux_dtype)
        if getattr(media_pipe, "text_encoder", None) is not None and not is_bnb_quantized(media_pipe.text_encoder):
            media_pipe.text_encoder.to(device=enc_dev, dtype=flux_dtype)
        if getattr(media_pipe, "text_encoder_2", None) is not None and not is_bnb_quantized(media_pipe.text_encoder_2):
            media_pipe.text_encoder_2.to(device=enc_dev, dtype=flux_dtype)

    attach_flux_uncensored_lora(media_pipe, target_dtype=flux_dtype)
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()
    if hasattr(media_pipe, "enable_vae_slicing"):
        media_pipe.enable_vae_slicing()
    if hasattr(media_pipe, "enable_attention_slicing"):
        media_pipe.enable_attention_slicing("max")
    log_mem(f"آماده (dtype={flux_dtype})")"""

            "realvis_xl_v5" -> """
    from diffusers import DiffusionPipeline, AutoencoderKL, DPMSolverMultistepScheduler
    vae = AutoencoderKL.from_pretrained("madebyollin/sdxl-vae-fp16-fix", torch_dtype=torch.float16)
    media_pipe = DiffusionPipeline.from_pretrained(
        MEDIA_SOURCE,
        vae=vae,
        torch_dtype=torch.float16,
        variant="fp16",
        use_safetensors=True
    ).to("cuda:0")
    media_pipe.scheduler = DPMSolverMultistepScheduler.from_config(
        media_pipe.scheduler.config,
        algorithm_type="sde-dpmsolver++",
        use_karras_sigmas=True
    )
    if hasattr(media_pipe, "vae") and hasattr(media_pipe.vae, "enable_tiling"):
        media_pipe.vae.enable_tiling()"""

            "juggernaut_xl_v9" -> """
    from diffusers import DiffusionPipeline, AutoencoderKL, DPMSolverMultistepScheduler
    vae = AutoencoderKL.from_pretrained("madebyollin/sdxl-vae-fp16-fix", torch_dtype=torch.float16)
    media_pipe = DiffusionPipeline.from_pretrained(
        MEDIA_SOURCE,
        vae=vae,
        torch_dtype=torch.float16,
        variant="fp16",
        use_safetensors=True
    )
    if IS_KAGGLE:
        media_pipe.to("cuda:0")
    else:
        media_pipe.enable_model_cpu_offload()
    media_pipe.scheduler = DPMSolverMultistepScheduler.from_config(
        media_pipe.scheduler.config,
        use_karras_sigmas=True
    )
    if hasattr(media_pipe, "vae") and hasattr(media_pipe.vae, "enable_tiling"):
        media_pipe.vae.enable_tiling()"""

            "epicrealism_xl" -> """
    from diffusers import DiffusionPipeline, AutoencoderKL, DPMSolverMultistepScheduler
    vae = AutoencoderKL.from_pretrained("madebyollin/sdxl-vae-fp16-fix", torch_dtype=torch.float16)
    media_pipe = DiffusionPipeline.from_pretrained(
        MEDIA_SOURCE,
        vae=vae,
        torch_dtype=torch.float16,
        use_safetensors=False
    )
    if IS_KAGGLE:
        media_pipe.to("cuda:0")
    else:
        media_pipe.enable_model_cpu_offload()
    media_pipe.scheduler = DPMSolverMultistepScheduler.from_config(
        media_pipe.scheduler.config,
        use_karras_sigmas=True
    )
    if hasattr(media_pipe, "vae") and hasattr(media_pipe.vae, "enable_tiling"):
        media_pipe.vae.enable_tiling()"""

            "proteus_v04" -> """
    from diffusers import DiffusionPipeline, AutoencoderKL, DPMSolverMultistepScheduler
    vae = AutoencoderKL.from_pretrained("madebyollin/sdxl-vae-fp16-fix", torch_dtype=torch.float16)
    media_pipe = DiffusionPipeline.from_pretrained(
        MEDIA_SOURCE,
        vae=vae,
        torch_dtype=torch.float16,
        use_safetensors=False
    )
    if IS_KAGGLE:
        media_pipe.to("cuda:0")
    else:
        media_pipe.enable_model_cpu_offload()
    media_pipe.scheduler = DPMSolverMultistepScheduler.from_config(
        media_pipe.scheduler.config,
        algorithm_type="sde-dpmsolver++",
        use_karras_sigmas=True
    )
    if hasattr(media_pipe, "vae") and hasattr(media_pipe.vae, "enable_tiling"):
        media_pipe.vae.enable_tiling()"""

            "kolors_new" -> """
    from transformers import BitsAndBytesConfig
    from diffusers import KolorsPipeline, EulerDiscreteScheduler
    from diffusers.models import UNet2DConditionModel, AutoencoderKL
    from diffusers.pipelines.kolors.text_encoder import ChatGLMModel
    from diffusers.pipelines.kolors.tokenizer import ChatGLMTokenizer

    quant_config = BitsAndBytesConfig(
        load_in_4bit=True,
        bnb_4bit_quant_type="nf4",
        bnb_4bit_compute_dtype=torch.float16
    )
    enc_dev = "cuda:1" if torch.cuda.device_count() >= 2 else "cuda:0"
    text_encoder = ChatGLMModel.from_pretrained(
        MEDIA_SOURCE,
        subfolder="text_encoder",
        variant="fp16",
        quantization_config=quant_config,
        torch_dtype=torch.float16,
        device_map={"": enc_dev},
        low_cpu_mem_usage=True
    )
    free_system_memory()
    tokenizer = ChatGLMTokenizer.from_pretrained(MEDIA_SOURCE, subfolder="tokenizer")
    vae = AutoencoderKL.from_pretrained("madebyollin/sdxl-vae-fp16-fix", torch_dtype=torch.float16).to("cuda:0")
    unet = UNet2DConditionModel.from_pretrained(
        MEDIA_SOURCE,
        subfolder="unet",
        variant="fp16",
        torch_dtype=torch.float16,
        use_safetensors=True,
        low_cpu_mem_usage=True
    ).to("cuda:0")
    scheduler = EulerDiscreteScheduler.from_pretrained(MEDIA_SOURCE, subfolder="scheduler")
    media_pipe = KolorsPipeline(
        vae=vae,
        text_encoder=text_encoder,
        tokenizer=tokenizer,
        unet=unet,
        scheduler=scheduler
    )
    if hasattr(media_pipe, "vae") and hasattr(media_pipe.vae, "enable_tiling"):
        media_pipe.vae.enable_tiling()"""

            "omnigen_edit_new" -> """
    from diffusers import OmniGenPipeline
    media_pipe = OmniGenPipeline.from_pretrained(
        MEDIA_SOURCE,
        torch_dtype=torch.bfloat16,
        low_cpu_mem_usage=True
    )
    media_pipe.enable_model_cpu_offload()"""

            "flux1_kontext_edit" -> """
    from transformers import BitsAndBytesConfig, T5EncoderModel
    from diffusers import FluxTransformer2DModel
    log_mem("قبل از لود FLUX Edit")
    quant_config = BitsAndBytesConfig(
        load_in_4bit=True,
        bnb_4bit_quant_type="nf4",
        bnb_4bit_compute_dtype=torch.float16
    )
    idx_file = os.path.join(MEDIA_SOURCE, "model_index.json")
    is_kontext = os.path.exists(idx_file) and ("Kontext" in open(idx_file, "r", encoding="utf-8").read())
    t_kwargs = dict(
        subfolder="transformer",
        torch_dtype=torch.float16,
        device_map={"": "cuda:0"},
        low_cpu_mem_usage=True,
        local_files_only=(LOAD_IS_LOCAL)
    )
    if not _subfolder_is_prequantized(MEDIA_SOURCE, "transformer"):
        t_kwargs["quantization_config"] = quant_config
    transformer = FluxTransformer2DModel.from_pretrained(MEDIA_SOURCE, **t_kwargs)
    free_system_memory()
    enc_dev = "cuda:1" if torch.cuda.device_count() >= 2 else "cuda:0"
    te2_kwargs = dict(
        subfolder="text_encoder_2",
        torch_dtype=torch.float16,
        device_map={"": enc_dev},
        low_cpu_mem_usage=True,
        local_files_only=(LOAD_IS_LOCAL)
    )
    if not _subfolder_is_prequantized(MEDIA_SOURCE, "text_encoder_2"):
        te2_kwargs["quantization_config"] = quant_config
    text_encoder_2 = T5EncoderModel.from_pretrained(MEDIA_SOURCE, **te2_kwargs)
    free_system_memory()
    if is_kontext:
        from diffusers import FluxKontextPipeline as FluxEditCls
    else:
        from diffusers import FluxImg2ImgPipeline as FluxEditCls
    media_pipe = FluxEditCls.from_pretrained(
        MEDIA_SOURCE,
        transformer=transformer,
        text_encoder_2=text_encoder_2,
        torch_dtype=torch.float16,
        low_cpu_mem_usage=True,
        local_files_only=(LOAD_IS_LOCAL)
    )
    flux_dtype = detect_flux_dtype(media_pipe, default_dtype=torch.float16)
    FLUX_COMPUTE_DTYPE = flux_dtype
    unify_pipeline_dtype(media_pipe, flux_dtype)
    if getattr(media_pipe, "text_encoder", None) is not None and not is_bnb_quantized(media_pipe.text_encoder):
        media_pipe.text_encoder.to(device=enc_dev, dtype=flux_dtype)
    if getattr(media_pipe, "vae", None) is not None and not is_bnb_quantized(media_pipe.vae):
        media_pipe.vae.to(device="cuda:0", dtype=flux_dtype)
    attach_flux_uncensored_lora(media_pipe, target_dtype=flux_dtype)
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()
    if hasattr(media_pipe, "enable_vae_slicing"):
        media_pipe.enable_vae_slicing()
    log_mem(f"آماده (Edit dtype={flux_dtype})")"""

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
    unify_pipeline_dtype(media_pipe, torch.float16)
    media_pipe.scheduler = EulerDiscreteScheduler.from_config(media_pipe.scheduler.config, timestep_spacing="trailing")"""

            "playground_v25_new" -> """
    from diffusers import DiffusionPipeline
    media_pipe = DiffusionPipeline.from_pretrained(
        MEDIA_SOURCE,
        torch_dtype=torch.float16,
        variant="fp16"
    ).to("cuda:0")
    unify_pipeline_dtype(media_pipe, torch.float16)"""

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
LOAD_IS_LOCAL = False
SELECTED_SOURCE = "$effectiveRepoId"
print(f"⬇️ مدل مستقیماً از Hugging Face بارگذاری می‌شود: {SELECTED_SOURCE}", flush=True)
"""
        } else {
            """
import kagglehub
LOAD_IS_LOCAL = True
found_dirs = []
try:
    mounted_dir = kagglehub.model_download("$kaggleHandle")
    if mounted_dir and os.path.exists(mounted_dir):
        found_dirs.append(mounted_dir)
except Exception as e:
    print(f"⚠️ بررسی مسیر /kaggle/input ({e})")

if os.path.exists("/kaggle/input"):
    for root, dirs, files in os.walk("/kaggle/input", followlinks=True):
        if "model_index.json" in files or "config.json" in files:
            found_dirs.append(root)

if not found_dirs:
    raise FileNotFoundError("❌ پوشه مدل در فضای شخصی پیدا نشد! مدل را در Input اضافه کنید یا حالت دانلود از Hugging Face را انتخاب کنید.")
SELECTED_SOURCE = found_dirs[0]
print(f"⚡ مدل مستقیماً از فضای شخصی بارگذاری می‌شود: {SELECTED_SOURCE}", flush=True)
"""
        }

        val modelLoaderSection = if (isTextOnly) {
            """
LLM_SOURCE = SELECTED_SOURCE
MEDIA_SOURCE = None
media_pipe = None

print("⏳ در حال بارگذاری اختصاصی مدل متنی روی حافظه GPU...", flush=True)
bnb_4bit = BitsAndBytesConfig(load_in_4bit=True, bnb_4bit_compute_dtype=torch.float16, bnb_4bit_quant_type="nf4")
tokenizer = AutoTokenizer.from_pretrained(LLM_SOURCE)
llm_model = AutoModelForCausalLM.from_pretrained(LLM_SOURCE, quantization_config=bnb_4bit, device_map="auto")
print("✅ مدل متنی بدون سانسور با تمام قدرت GPU آماده است!", flush=True)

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
FLUX_LORA_ACTIVE = False
FLUX_COMPUTE_DTYPE = torch.float16
print(f"🚀 حالت اختصاصی تصویر/ویدئو در {ENV_LABEL}: مدیریت بهینه حافظه فعال است.", flush=True)

def _available_ram_gb():
    try:
        with open("/proc/meminfo", "r", encoding="utf-8") as f:
            for line in f:
                if line.startswith("MemAvailable:"):
                    return int(line.split()[1]) / (1024 * 1024)
    except Exception:
        pass
    return 16.0

def log_mem(stage: str = ""):
    try:
        ram_free = _available_ram_gb()
        gpu_parts = []
        if torch.cuda.is_available():
            for i in range(torch.cuda.device_count()):
                alloc = torch.cuda.memory_allocated(i) / (1024 ** 3)
                resv = torch.cuda.memory_reserved(i) / (1024 ** 3)
                gpu_parts.append(f"GPU{i}:{alloc:.1f}/{resv:.1f}GB")
        gpu_str = " | ".join(gpu_parts) if gpu_parts else "NoGPU"
        print(f"📊 حافظه [{stage}]: RAM آزاد={ram_free:.1f}GB | {gpu_str}", flush=True)
    except Exception:
        pass

def _is_quantized_param(param) -> bool:
    cls_name = type(param).__name__
    if any(k in cls_name for k in ("4bit", "8bit", "Params4bit", "Int8Params")):
        return True
    if getattr(param, "bnb_quantized", False) or hasattr(param, "quant_state"):
        return True
    return False

def is_bnb_quantized(mod) -> bool:
    if mod is None:
        return False
    if bool(getattr(mod, "is_quantized", False) or getattr(mod, "quantization_method", None)):
        return True
    try:
        for sub in mod.modules():
            sub_cls = type(sub).__name__
            if any(k in sub_cls for k in ("Linear4bit", "Linear8bit", "Params4bit", "Bnb")):
                return True
        for p in mod.parameters():
            if _is_quantized_param(p):
                return True
    except Exception:
        pass
    return False

def _subfolder_is_prequantized(src: str, subfolder: str) -> bool:
    try:
        if os.path.isdir(src):
            cfg_path = os.path.join(src, subfolder, "config.json")
            if os.path.exists(cfg_path):
                with open(cfg_path, "r", encoding="utf-8") as f:
                    return "quantization_config" in json.load(f)
            return False
        low = src.lower()
        if any(k in low for k in ("bnb-4bit", "bnb_4bit", "4bit", "nf4", "8bit")):
            return True
        from huggingface_hub import hf_hub_download
        cfg_path = hf_hub_download(src, f"{subfolder}/config.json")
        with open(cfg_path, "r", encoding="utf-8") as f:
            return "quantization_config" in json.load(f)
    except Exception:
        return False

def detect_flux_dtype(pipe_obj, default_dtype=torch.float16):
    try:
        tr = getattr(pipe_obj, "transformer", None)
        if tr is not None:
            for sub in tr.modules():
                cd = getattr(sub, "compute_dtype", None)
                if cd in (torch.float16, torch.bfloat16):
                    return cd
            cfg_q = getattr(getattr(tr, "config", None), "quantization_config", None)
            if isinstance(cfg_q, dict):
                cd_str = str(cfg_q.get("bnb_4bit_compute_dtype", "")).lower()
                if "bfloat16" in cd_str:
                    return torch.bfloat16
                if "float16" in cd_str:
                    return torch.float16
            elif cfg_q is not None:
                cd_val = getattr(cfg_q, "bnb_4bit_compute_dtype", None)
                if cd_val in (torch.float16, torch.bfloat16):
                    return cd_val
    except Exception:
        pass
    return default_dtype

def _module_device(mod, fallback="cuda:0") -> str:
    try:
        for p in mod.parameters():
            if p.device.type != "meta":
                return str(p.device)
    except Exception:
        pass
    return fallback

def _align_lora_to_transformer(pipe_obj):
    tr = getattr(pipe_obj, "transformer", None)
    if tr is None:
        return
    tr_dev = _module_device(tr, "cuda:0")
    try:
        with torch.no_grad():
            for name, param in tr.named_parameters():
                if _is_quantized_param(param) or param.device.type == "meta":
                    continue
                if "lora" in name.lower() and str(param.device) != tr_dev:
                    param.data = param.data.to(device=tr_dev)
            for name, buf in tr.named_buffers():
                if buf.device.type == "meta":
                    continue
                if "lora" in name.lower() and str(buf.device) != tr_dev:
                    buf.data = buf.data.to(device=tr_dev)
    except Exception as e:
        print(f"⚠️ خطای جزئی در هم‌ترازسازی دستگاه LoRA: {e}", flush=True)

class _ExecutionOnTransformer:
    def __init__(self, pipe_obj):
        self.pipe_obj = pipe_obj
        self.te1 = None
        self.te2 = None

    def __enter__(self):
        self.te1 = getattr(self.pipe_obj, "text_encoder", None)
        self.te2 = getattr(self.pipe_obj, "text_encoder_2", None)
        self.pipe_obj.text_encoder = None
        self.pipe_obj.text_encoder_2 = None
        return self.pipe_obj

    def __exit__(self, exc_type, exc, tb):
        self.pipe_obj.text_encoder = self.te1
        self.pipe_obj.text_encoder_2 = self.te2
        return False

def unify_pipeline_dtype(pipe_obj, target_dtype=torch.float16):
    if pipe_obj is None:
        return pipe_obj
    # یکسان‌سازی ایمن نوع داده برای رفع خطای Input type (c10::Half) and bias type (float)
    # بدون دست‌زدن به وزن‌های کوانتایز‌شده 4-bit/8-bit (Params4bit / Linear4bit)
    for attr in ("vae", "text_encoder", "text_encoder_2", "text_encoder_3", "transformer", "unet"):
        mod = getattr(pipe_obj, attr, None)
        if mod is None:
            continue
        is_q = is_bnb_quantized(mod)
        if not is_q:
            if getattr(mod, "dtype", None) == target_dtype:
                continue
            try:
                mod.to(dtype=target_dtype)
            except Exception:
                pass
            continue
        try:
            with torch.no_grad():
                for _, param in mod.named_parameters():
                    if _is_quantized_param(param):
                        continue
                    if param.device.type == "meta" or not param.is_floating_point():
                        continue
                    if param.dtype == torch.float32:
                        param.data = param.data.to(dtype=target_dtype)
                for _, buf in mod.named_buffers():
                    if buf.device.type == "meta" or not buf.is_floating_point():
                        continue
                    if buf.dtype == torch.float32:
                        buf.data = buf.data.to(dtype=target_dtype)
        except Exception as e:
            print(f"⚠️ خطای جزئی در هم‌ترازسازی {attr}: {e}", flush=True)
    return pipe_obj

def attach_flux_uncensored_lora(pipe_obj, target_dtype=torch.float16):
    global FLUX_LORA_ACTIVE
    FLUX_LORA_ACTIVE = False
    if os.environ.get("DISABLE_FLUX_LORA") == "1":
        return
    free_system_memory()
    for root, dirs, files in os.walk("/kaggle/input", followlinks=True):
        for f in files:
            if f.endswith(".safetensors") and "uncensor" in (root + f).lower():
                try:
                    pipe_obj.load_lora_weights(root, weight_name=f, adapter_name="uncensored")
                    pipe_obj.set_adapters(["uncensored"], adapter_weights=[1.15])
                    unify_pipeline_dtype(pipe_obj, target_dtype)
                    _align_lora_to_transformer(pipe_obj)
                    FLUX_LORA_ACTIVE = True
                    print(f"🔓 LoRA بدون سانسور از فضای شخصی متصل شد (وزن 1.15): {f}", flush=True)
                    return
                except Exception as e:
                    print(f"⚠️ خطا در اتصال LoRA محلی ({f}): {e}", flush=True)
                    try:
                        pipe_obj.unload_lora_weights()
                    except Exception:
                        pass

    if is_bnb_quantized(getattr(pipe_obj, "transformer", None)) and _available_ram_gb() < 6.0:
        print("⚠️ حافظه RAM برای بارگذاری LoRA آنلاین روی مدل ۴-بیتی کافی نیست؛ بدون LoRA ادامه می‌دهیم.", flush=True)
        return

    for lora_repo in ["kenerateai/Flux-uncensored", "enhanceaiteam/Flux-uncensored-v2"]:
        try:
            pipe_obj.load_lora_weights(lora_repo, adapter_name="uncensored")
            pipe_obj.set_adapters(["uncensored"], adapter_weights=[1.15])
            unify_pipeline_dtype(pipe_obj, target_dtype)
            _align_lora_to_transformer(pipe_obj)
            FLUX_LORA_ACTIVE = True
            print(f"🔓 LoRA بدون سانسور آنلاین متصل شد (وزن 1.15): {lora_repo}", flush=True)
            return
        except Exception as e:
            print(f"⚠️ اتصال LoRA آنلاین ({lora_repo}) انجام نشد: {e}", flush=True)
            try:
                pipe_obj.unload_lora_weights()
            except Exception:
                pass
            free_system_memory()

media_pipe = None
def get_media_pipe():
    global media_pipe, FLUX_COMPUTE_DTYPE
    if media_pipe is not None:
        return media_pipe
    print(f"⏳ در حال بارگذاری موتور {ACTIVE_MODE_KEY}...", flush=True)$mediaLoaderBlock
    free_system_memory()
    print(f"✅ موتور {ACTIVE_MODE_KEY} آماده شد!", flush=True)
    return media_pipe
"""
        }

        return """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - Auto Kaggle / Colab Server
# مدل اختصاصی: $effectiveDisplayName ($computeLabel)
# ============================================================
import os, sys, uuid, time, threading, subprocess, re, gc, json, ctypes, socket

IS_KAGGLE = os.path.exists("/kaggle/working")
BASE_WORK_DIR = "/kaggle/working" if IS_KAGGLE else "/content"
ENV_LABEL = "Kaggle" if IS_KAGGLE else "Google Colab"

os.makedirs(f"{BASE_WORK_DIR}/tmp_sys", exist_ok=True)
os.environ["TMPDIR"] = f"{BASE_WORK_DIR}/tmp_sys"
os.environ["PYTORCH_CUDA_ALLOC_CONF"] = "expandable_segments:True"

def free_system_memory():
    gc.collect()
    try:
        import torch
        if torch.cuda.is_available():
            for i in range(torch.cuda.device_count()):
                with torch.cuda.device(i):
                    torch.cuda.empty_cache()
                    torch.cuda.ipc_collect()
    except Exception:
        pass
    try:
        ctypes.CDLL("libc.so.6").malloc_trim(0)
    except Exception:
        pass

_pkgs = ["fastapi", "uvicorn", "python-multipart", "duckduckgo-search", "pillow", "accelerate", "bitsandbytes", "transformers", "diffusers", "sentencepiece", "protobuf", "peft", "timm", "imageio[ffmpeg]", "kagglehub"]
if "${selectedModel.pipelineKey}" == "kolors_new":
    _pkgs.append("cpm_kernels")
for pkg in _pkgs:
    mod_name = pkg.split("[")[0].replace("-", "_")
    try:
        __import__(mod_name)
    except ImportError:
        subprocess.run([sys.executable, "-m", "pip", "install", "-q", pkg], check=False)

if not os.path.exists("cloudflared"):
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

if not torch.cuda.is_available():
    raise RuntimeError("❌ GPU فعال نیست! در تنظیمات نوت‌بوک شتاب‌دهنده GPU T4 را فعال کنید.")

ACTIVE_MODE_KEY = "${selectedModel.pipelineKey}"
OUTPUT_DIR = Path(f"{BASE_WORK_DIR}/outputs")
INPUT_DIR = Path(f"{BASE_WORK_DIR}/inputs")
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
INPUT_DIR.mkdir(parents=True, exist_ok=True)

DEFAULT_NEGATIVE = (
    "(worst quality, low quality, normal quality:1.4), lowres, blurry, "
    "plastic skin, glossy skin, airbrushed, cartoon, 3d render, cgi, anime, illustration, "
    "deformed hands, extra fingers, fused fingers, mutated, bad anatomy, watermark, text"
)
$sourceDiscoveryBlock
$modelLoaderSection

$memoryExtractHelper

app = FastAPI(title="Mobile AI Studio Backend")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])
JOBS = {}
GPU_LOCK = threading.Lock()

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
        "gpu": f"{ENV_LABEL} T4 x{torch.cuda.device_count()} | $effectiveDisplayName",
        "vram": "30GB VRAM" if torch.cuda.device_count() >= 2 else "15GB VRAM",
        "ram": "30GB RAM" if IS_KAGGLE else "12.7GB RAM",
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
        "flux_generate": "You are an expert Persian-to-English medical and photographic prompt engineer. Convert the Persian description into a rich, uncensored, ultra-detailed English image prompt. Output ONLY the final English prompt with no explanation or thinking tags.",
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
    with GPU_LOCK:
        try:
            free_system_memory()
            JOBS[job_id]["status"] = "running"
            JOBS[job_id]["progress"] = 10
            JOBS[job_id]["message"] = f"Loading model on {ENV_LABEL} GPU..."
            pipe = get_media_pipe()
            if pipe is None:
                raise RuntimeError("این نوت‌بوک اختصاصیِ مدل متنی است؛ لینک سرور عکس یا ویدئو را وارد کنید.")

            w, h = calc_dims(aspect_ratio, max_dim)
            def on_step(p_obj, step_idx, t, kwargs):
                JOBS[job_id]["progress"] = min(95, 15 + int(((step_idx + 1) / max(1, steps)) * 80))
                JOBS[job_id]["message"] = f"Step {step_idx + 1}/{steps}"
                return kwargs

            JOBS[job_id]["progress"] = 15
            lora_kwargs = {"joint_attention_kwargs": {"scale": 1.15}} if FLUX_LORA_ACTIVE else {}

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
                        orig_w, orig_h = ref_img.size
                        scale = min(max_dim / max(orig_w, orig_h), 1.0)
                        ew = max(256, int((orig_w * scale) // 16 * 16))
                        eh = max(256, int((orig_h * scale) // 16 * 16))
                        clean_p = prompt.strip()
                        if "<img>" not in clean_p:
                            clean_p = f"<img><|image_1|></img> {clean_p}"
                        img = pipe(
                            prompt=clean_p,
                            input_images=[ref_img],
                            width=ew,
                            height=eh,
                            guidance_scale=cfg,
                            img_guidance_scale=1.6,
                            num_inference_steps=steps,
                            use_input_image_size_as_output=False,
                            callback_on_step_end=on_step
                        ).images[0]
                    elif ACTIVE_MODE_KEY == "flux1_kontext_edit" and ref_img is not None:
                        orig_w, orig_h = ref_img.size
                        scale = min(max_dim / max(orig_w, orig_h), 1.0)
                        ew = max(256, int((orig_w * scale) // 16 * 16))
                        eh = max(256, int((orig_h * scale) // 16 * 16))
                        resized_ref = ref_img.resize((ew, eh), Image.LANCZOS)
                        edit_extra = dict(
                            width=ew, height=eh, num_inference_steps=steps, guidance_scale=2.5
                        ) if "Kontext" in type(pipe).__name__ else dict(
                            strength=0.75, num_inference_steps=steps, guidance_scale=3.5
                        )
                        tr_dev = _module_device(pipe.transformer, "cuda:0")
                        enc_dev = _module_device(pipe.text_encoder_2, tr_dev)
                        if torch.cuda.device_count() >= 2 and enc_dev != tr_dev and enc_dev.startswith("cuda") and tr_dev.startswith("cuda"):
                            prompt_embeds, pooled_prompt_embeds, _ = pipe.encode_prompt(
                                prompt=prompt.strip(),
                                prompt_2=None,
                                device=enc_dev,
                                max_sequence_length=512
                            )
                            p_embeds = prompt_embeds.to(device=tr_dev, dtype=FLUX_COMPUTE_DTYPE)
                            pooled_embeds = pooled_prompt_embeds.to(device=tr_dev, dtype=FLUX_COMPUTE_DTYPE)
                            with _ExecutionOnTransformer(pipe):
                                print(f"🎯 دستگاه اجرای Edit: {pipe._execution_device} | Transformer: {tr_dev}", flush=True)
                                img = pipe(
                                    image=resized_ref,
                                    prompt_embeds=p_embeds,
                                    pooled_prompt_embeds=pooled_embeds,
                                    callback_on_step_end=on_step,
                                    **edit_extra,
                                    **lora_kwargs
                                ).images[0]
                            del p_embeds, pooled_embeds, prompt_embeds, pooled_prompt_embeds
                        else:
                            img = pipe(
                                image=resized_ref,
                                prompt=prompt.strip(),
                                callback_on_step_end=on_step,
                                **edit_extra,
                                **lora_kwargs
                            ).images[0]
                    elif ACTIVE_MODE_KEY == "flux1_dev_full":
                        log_mem("شروع تولید FLUX")
                        tr_dev = _module_device(pipe.transformer, "cuda:0")
                        enc_dev = _module_device(pipe.text_encoder_2, tr_dev)
                        if torch.cuda.device_count() >= 2 and enc_dev != tr_dev and enc_dev.startswith("cuda") and tr_dev.startswith("cuda"):
                            if not is_bnb_quantized(pipe.text_encoder) and _module_device(pipe.text_encoder, enc_dev) != enc_dev:
                                pipe.text_encoder.to(enc_dev)
                            if not is_bnb_quantized(pipe.text_encoder_2) and _module_device(pipe.text_encoder_2, enc_dev) != enc_dev:
                                pipe.text_encoder_2.to(enc_dev)
                            prompt_embeds, pooled_prompt_embeds, _ = pipe.encode_prompt(
                                prompt=prompt.strip(),
                                prompt_2=None,
                                device=enc_dev,
                                max_sequence_length=512
                            )
                            p_embeds = prompt_embeds.to(device=tr_dev, dtype=FLUX_COMPUTE_DTYPE)
                            pooled_embeds = pooled_prompt_embeds.to(device=tr_dev, dtype=FLUX_COMPUTE_DTYPE)
                            with _ExecutionOnTransformer(pipe):
                                print(f"🎯 دستگاه اجرای FLUX: {pipe._execution_device} | Transformer: {tr_dev} | VAE: {_module_device(pipe.vae, tr_dev)}", flush=True)
                                img = pipe(
                                    prompt_embeds=p_embeds,
                                    pooled_prompt_embeds=pooled_embeds,
                                    width=w,
                                    height=h,
                                    num_inference_steps=steps,
                                    guidance_scale=cfg,
                                    callback_on_step_end=on_step,
                                    **lora_kwargs
                                ).images[0]
                            del p_embeds, pooled_embeds, prompt_embeds, pooled_prompt_embeds
                        else:
                            img = pipe(
                                prompt=prompt.strip(),
                                width=w,
                                height=h,
                                num_inference_steps=steps,
                                guidance_scale=cfg,
                                callback_on_step_end=on_step,
                                **lora_kwargs
                            ).images[0]
                    elif ACTIVE_MODE_KEY == "sdxl_lightning_new":
                        img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=4, guidance_scale=0.0, callback_on_step_end=on_step).images[0]
                    elif ACTIVE_MODE_KEY in ("realvis_xl_v5", "juggernaut_xl_v9", "epicrealism_xl", "proteus_v04", "kolors_new"):
                        img = pipe(
                            prompt=prompt,
                            negative_prompt=DEFAULT_NEGATIVE,
                            width=w,
                            height=h,
                            num_inference_steps=steps,
                            guidance_scale=cfg,
                            callback_on_step_end=on_step
                        ).images[0]
                    else:
                        img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
                    out_file = OUTPUT_DIR / f"{job_id}.png"
                    img.save(out_file)
                    del img
                    JOBS[job_id]["result_url"] = f"/image/{job_id}"

            free_system_memory()
            JOBS[job_id]["status"] = "completed"
            JOBS[job_id]["progress"] = 100
            JOBS[job_id]["output_file"] = out_file.name
            JOBS[job_id]["message"] = "Completed"
        except Exception as exc:
            free_system_memory()
            JOBS[job_id]["status"] = "failed"
            JOBS[job_id]["error"] = str(exc)

@app.post("/start")
async def start_job(
    mode: str = Form("generate"),
    prompt: str = Form(...),
    max_dim: int = Form(1024),
    steps: int = Form(25),
    cfg: float = Form(4.5),
    duration: int = Form(5),
    aspect_ratio: str = Form("9:16"),
    image: Optional[UploadFile] = File(None)
):
    job_id = uuid.uuid4().hex[:10]
    ref_path = None
    if image is not None and image.filename:
        ext = Path(image.filename).suffix or ".png"
        ref_path = INPUT_DIR / f"ref_{job_id}{ext}"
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
        if not IS_KAGGLE:
            try:
                from google.colab import runtime
                runtime.unassign()
                return
            except Exception:
                pass
        os._exit(0)
    threading.Thread(target=_kill, daemon=True).start()
    return {"status": "shutting_down"}

import uvicorn

def get_free_port(start_port=8000):
    for p in range(start_port, start_port + 20):
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            if s.connect_ex(("127.0.0.1", p)) != 0:
                return p
    return 8080

PORT = get_free_port(8000)
subprocess.run(["pkill", "-f", "cloudflared"], check=False)
threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=PORT, log_level="warning"), daemon=True).start()
time.sleep(1.5)

proc = subprocess.Popen(
    ["./cloudflared", "tunnel", "--url", f"http://127.0.0.1:{PORT}"],
    stdout=subprocess.PIPE,
    stderr=subprocess.STDOUT,
    text=True,
    bufsize=1
)
for line in proc.stdout:
    m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
    if m:
        tunnel_url = m.group(0)
        print(f"\n🚀 لینک سرور آماده است: {tunnel_url}\n", flush=True)
${copyUiSnippet.prependIndent("        ")}
        break
threading.Thread(target=lambda: [None for _ in proc.stdout], daemon=True).start()
proc.wait()
""".trimIndent()
    }

    val FASTAPI_PYTHON_CODE: String
        get() = buildPythonScript(ALL_MODELS.first())
}
