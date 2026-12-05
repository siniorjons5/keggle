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
        // ==================== بخش ۱: کار با متن و پرامپت (سرور شماره ۱) ====================
        AiModelSpec(
            id = "qwen35_27b",
            name = "Qwen3.5-27B Abliterated (نسخه اصلی بدون سانسور)",
            repoId = "huihui-ai/Huihui-Qwen3.5-27B-abliterated",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۷ میلیاردی (27B)",
            sizeInfo = "حجم ~۵۵ گیگ | مصرف ۱۷ گیگ VRAM (حالت 4-bit)",
            bestFor = "پرامپت‌نویسی سینمایی فوق‌حرفه‌ای، درک عمیق فارسی و نگارش آزاد",
            strengths = "نسل جدید Qwen 3.5 بدون سانسور، استفاده کامل از هر دو گرافیک T4 x2 برای حداکثر هوش",
            usageNotes = "بهترین گزینه برای سرور متن جهت تبدیل پرامپت‌های فارسی به انگلیسی سینمایی.",
            pipelineKey = "llm_qwen35_27b"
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
            usageNotes = "مناسب برای کارهای تحلیلی، پژوهشی و کدنویسی.",
            pipelineKey = "llm_reasoning"
        ),
        AiModelSpec(
            id = "qwen3_8b",
            name = "Qwen3-8B Abliterated (سریع)",
            repoId = "huihui-ai/Huihui-Qwen3-8B-abliterated-v2",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۸ میلیاردی (8B)",
            sizeInfo = "حجم ~۸.۵ گیگ | مصرف ۵.۵ گیگ VRAM",
            bestFor = "مترجم پرامپت فوق‌سریع + چت و جستجوی وب",
            strengths = "بدون سانسور، بسیار سریع (~۵۰ توکن/ثانیه)، بارگذاری در کمتر از ۴۰ ثانیه",
            usageNotes = "مناسب زمانی که می‌خواهید سرور متن در چند ثانیه آماده شود.",
            pipelineKey = "llm_8b"
        ),
        AiModelSpec(
            id = "mistral_nemo_heretic_12b",
            name = "Mistral-Nemo 12B Heretic Uncensored",
            repoId = "DavidAU/Mistral-Nemo-2407-12B-Thinking-Claude-Gemini-GPT5.2-Uncensored-HERETIC",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۱۲.۲ میلیاردی (12B)",
            sizeInfo = "حجم ~۲۴.۵ گیگ | مصرف ۸ گیگ VRAM (حالت 4-bit)",
            bestFor = "داستان‌پردازی بی‌پرده، پرامپت‌نویسی سینمایی و استدلال سریع",
            strengths = "سانسورزدایی شده با روش Heretic، آموزش‌دیده با داده‌های Claude/Gemini/GPT-5.2",
            usageNotes = "بسیار سریع و خوش‌فکر در توصیف صحنه‌های تصویری.",
            pipelineKey = "llm_heretic_12b"
        ),
        AiModelSpec(
            id = "gemma4_26b",
            name = "Gemma-4 26B-A4B MoE Abliterated",
            repoId = "huihui-ai/Huihui-gemma-4-26B-A4B-it-abliterated",
            category = GeneratorCategory.TEXT,
            paramsBillion = "۲۶ میلیاردی MoE (۴B فعال)",
            sizeInfo = "حجم ~۵۱ گیگ | مصرف ۱۶ گیگ VRAM (حالت 4-bit)",
            bestFor = "چت طولانی، تحلیل وب و پاسخ‌گویی فوق‌سریع",
            strengths = "معماری ترکیبی (MoE) با سرعت بالا (~۳۵ توکن/ثانیه) و حافظه متنی ۲۵۶K",
            usageNotes = "هوش یک مدل ۲۶ میلیاردی را با سرعت بالا ارائه می‌دهد.",
            pipelineKey = "llm_gemma"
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
            usageNotes = "به صورت خودکار روی دو گرافیک T4 توزیع می‌شود.",
            pipelineKey = "llm_gpt_oss_20b"
        ),

        // ==================== بخش ۲: کار با عکس (سرور شماره ۲ - قبلی‌ها + NEW) ====================
        AiModelSpec(
            id = "qwen_image_20b",
            name = "Qwen-Image 20B (غول کیفیت تصویر)",
            repoId = "ovedrive/qwen-image-4bit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۲۰ میلیاردی پرچم‌دار (20B)",
            sizeInfo = "توزیع روی هر دو GPU (T4 x2) + VAE Tiling",
            bestFor = "بالاترین کیفیت پرتره، نورپردازی سینمایی و نوشتن متن روی تصویر",
            strengths = "توزیع متوازن بین GPU 0 و GPU 1 برای جلوگیری از خطای Out of Memory",
            usageNotes = "Steps: 25-30 و CFG: 4.0. اگر ابعاد ۱۰۲۴ سنگین بود، ۸۹۶ یا ۷۶۸ را تست کنید.",
            pipelineKey = "qwen_image_20b"
        ),
        AiModelSpec(
            id = "flux1_dev_full",
            name = "FLUX.1 [dev] 12B (نسخه کامل مرجع)",
            repoId = "diffusers/FLUX.1-dev-bnb-4bit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی مرجع (12B)",
            sizeInfo = "توزیع روی هر دو GPU (T4 x2) | مصرف ~۱۴ گیگ VRAM",
            bestFor = "عکس‌های فوق‌واقع‌گرایانه، بافت طبیعی پوست و کنترل دقیق روی جزئیات",
            strengths = "نسخه اصلی و غیرفشرده FLUX.1-dev با تمام قدرت هر دو کارت T4",
            usageNotes = "تعداد مراحل (Steps) ۲۰ تا ۲۸ و CFG روی ۳.۵ عالی جواب می‌دهد.",
            pipelineKey = "flux1_dev_full"
        ),
        AiModelSpec(
            id = "qwen_image_edit_20b",
            name = "Qwen-Image-Edit 20B (ویرایش پرقدرت)",
            repoId = "ovedrive/qwen-image-edit-4bit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۲۰ میلیاردی تخصصی ویرایش (20B)",
            sizeInfo = "توزیع روی هر دو GPU (T4 x2) + VAE Tiling",
            bestFor = "ویرایش حرفه‌ای عکس، تغییر لباس، نور و پس‌زمینه با حفظ کامل چهره",
            strengths = "دقیق‌ترین موتور ویرایش تصویر متن‌باز با تقسیم بار بین دو گرافیک",
            usageNotes = "در استودیو عکس وارد تب «ویرایش» شوید، عکس مرجع را بدهید و دستور تغییر را بزنید.",
            pipelineKey = "qwen_image_edit_20b"
        ),
        AiModelSpec(
            id = "flux1_kontext",
            name = "FLUX.1 Kontext 12B (ویرایش هوشمند)",
            repoId = "eramth/flux-kontext-4bit",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۱۲ میلیاردی تخصصی ویرایش (12B)",
            sizeInfo = "توزیع روی هر دو GPU (T4 x2) | مصرف ~۱۳.۵ گیگ VRAM",
            bestFor = "تغییر ژست، استایل و محیط بدون نیاز به ماسک",
            strengths = "سرعت بالا و حفظ هویت سوژه با تمام منابع آزاد گرافیک",
            usageNotes = "در تب «ویرایش» عکس مرجع را آپلود کنید و دستور بدهید (Steps: 20, CFG: 2.5).",
            pipelineKey = "flux1_kontext"
        ),
        AiModelSpec(
            id = "z_image_turbo",
            name = "Z-Image-Turbo 6B (سریع و واقع‌گرایانه)",
            repoId = "Tongyi-MAI/Z-Image-Turbo",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۶ میلیاردی (6B)",
            sizeInfo = "توزیع روی هر دو GPU (T4 x2) | مصرف ~۱۵ گیگ VRAM",
            bestFor = "تولید سریع پرتره‌های سینمایی در فقط ۸ مرحله",
            strengths = "رندر بسیار سریع در حدود ۲۰ ثانیه بدون اشغال رم",
            usageNotes = "Steps را روی ۸ یا ۹ بگذارید.",
            pipelineKey = "z_image_turbo"
        ),
        AiModelSpec(
            id = "flux2_klein",
            name = "FLUX.2 [klein] 4B (فوق‌سریع)",
            repoId = "black-forest-labs/FLUX.2-klein-4B",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۴ میلیاردی نسل جدید (4B)",
            sizeInfo = "توزیع روی هر دو GPU (T4 x2) | مصرف ~۱۳ گیگ VRAM",
            bestFor = "تولید و ویرایش زیر ۲۰ ثانیه با تمام رم آزاد",
            strengths = "رندر آنی در ۴ تا ۸ مرحله بدون هیچ فشار به حافظه",
            usageNotes = "Steps را روی ۴ تا ۸ و CFG را روی ۱.۰ تا ۲.۵ تنظیم کنید.",
            pipelineKey = "flux2_klein"
        ),
        // --- مدل‌های جدید تست‌شده (NEW) ---
        AiModelSpec(
            id = "kolors_new",
            name = "NEW | Kwai-Kolors (درک کامل پرامپت)",
            repoId = "Kwai-Kolors/Kolors-diffusers",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "مدل استودیویی (ChatGLM)",
            sizeInfo = "اجرای fp16 + Sequential Offload روی T4",
            bestFor = "اجرای دقیق پرامپت‌های طولانی، لباس‌های پرجزئیات و پرتره استودیویی",
            strengths = "انکودر متنی ChatGLM بدون برش ۷۷ توکن؛ کیفیت عالی در رنگ و بافت",
            usageNotes = "Steps: 25 و CFG: 5.0 توصیه می‌شود.",
            pipelineKey = "kolors_new"
        ),
        AiModelSpec(
            id = "flux1_lite_new",
            name = "NEW | FLUX.1-Lite 8B (بدون نیاز به توکن)",
            repoId = "Freepik/flux.1-lite-8B",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "۸ میلیاردی سبک (8B)",
            sizeInfo = "اجرای fp16 + Sequential Offload روی T4",
            bestFor = "پرتره واقع‌گرایانه، نور طبیعی و اجرای کامل جزئیات بدون قفل مخزن",
            strengths = "نسخه سبک و باز از FLUX.1-dev با سرعت و دقت بالا",
            usageNotes = "Steps: 25-28 و CFG: 3.5 تنظیم کنید.",
            pipelineKey = "flux1_lite_new"
        ),
        AiModelSpec(
            id = "sdxl_lightning_new",
            name = "NEW | SDXL-Lightning 4-Step (موشک سرعت)",
            repoId = "ByteDance/SDXL-Lightning",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "نسخه ۴ مرحله‌ای (SDXL)",
            sizeInfo = "مستقیم روی cuda:0 (~۶.۵ گیگ VRAM)",
            bestFor = "تولید آنی تصویر در فقط ۴ مرحله (زیر ۱۰ ثانیه)",
            strengths = "سریع‌ترین موتور تولید عکس بدون نیاز به CPU offload",
            usageNotes = "حتماً Steps را روی 4 و CFG را روی 0.0 بگذارید.",
            pipelineKey = "sdxl_lightning_new"
        ),
        AiModelSpec(
            id = "playground_v25_new",
            name = "NEW | Playground v2.5 Aesthetic",
            repoId = "playgroundai/playground-v2.5-1024px-aesthetic",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "مدل زیبایی‌شناختی (SDXL)",
            sizeInfo = "مستقیم روی cuda:0 (~۶.۵ گیگ VRAM)",
            bestFor = "چهره‌های جذاب استودیویی و نورپردازی نرم در زمان کوتاه",
            strengths = "سرعت بسیار بالا روی تک‌کارت T4 بدون فشار به RAM",
            usageNotes = "Steps: 25-30 و CFG: 3.0. پرامپت‌های کوتاه‌تر بهتر نتیجه می‌دهند.",
            pipelineKey = "playground_v25_new"
        ),
        AiModelSpec(
            id = "omnigen_edit_new",
            name = "NEW | OmniGen v1 Edit (ویرایش بدون سانسور)",
            repoId = "Shitao/OmniGen-v1-diffusers",
            category = GeneratorCategory.IMAGE,
            paramsBillion = "موتور یکپارچه ویرایش دستوری",
            sizeInfo = "bfloat16 + Sequential Offload + Attention Slicing",
            bestFor = "تغییر رنگ لباس، استایل و محیط با دستور متنی و حفظ چهره",
            strengths = "بدون سانسور، بدون نیاز به ماسک، پشتیبانی مستقیم از عکس ورودی",
            usageNotes = "در تب «ویرایش» عکس مرجع را بدهید. ابعاد ۵۱۲ تا ۷۶۸ برای جلوگیری از OOM عالی است.",
            pipelineKey = "omnigen_edit_new"
        ),

        // ==================== بخش ۳: تولید ویدئو (سرور شماره ۳ - بهینه‌سازی ضد OOM) ====================
        AiModelSpec(
            id = "wan_t2v_14b",
            name = "Wan 2.1 T2V 14B (غول متن به ویدئو)",
            repoId = "Wan-AI/Wan2.1-T2V-14B-Diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱۴ میلیاردی پرچم‌دار (14B)",
            sizeInfo = "بهینه‌سازی 4-bit + Sequential Offload + VAE Tiling",
            bestFor = "ساخت سینمایی‌ترین ویدئوها از روی متن با فیزیک حرکت طبیعی",
            strengths = "۱۰ برابر قوی‌تر از نسخه ۱.۳B؛ مدیریت هوشمند حافظه برای جلوگیری از OOM",
            usageNotes = "مخصوص سرور ویدئوی اختصاصی؛ در تب «متن به ویدئو» پرامپت انگلیسی را وارد کنید.",
            pipelineKey = "wan_t2v_14b"
        ),
        AiModelSpec(
            id = "wan_i2v",
            name = "Wan 2.1 I2V 14B (غول عکس به ویدئو)",
            repoId = "Wan-AI/Wan2.1-I2V-14B-480P-Diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱۴ میلیاردی سینمایی (14B)",
            sizeInfo = "بهینه‌سازی 4-bit + Sequential Offload + VAE Tiling",
            bestFor = "متحرک‌سازی عکس‌های ساخته‌شده با Qwen-Image و FLUX",
            strengths = "حفظ دقیق چهره و جزئیات تصویر اولیه با بالاترین کیفیت حرکت",
            usageNotes = "در تب «عکس به ویدئو» فریم شروع را انتخاب کنید و حرکت را بنویسید.",
            pipelineKey = "wan_i2v"
        ),
        AiModelSpec(
            id = "hunyuan_video_13b",
            name = "HunyuanVideo 13B (غول ویدئویی Tencent)",
            repoId = "tencent/HunyuanVideo",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱۳ میلیاردی سینمایی (13B)",
            sizeInfo = "بهینه‌سازی 4-bit + VAE Tiling",
            bestFor = "صحنه‌های سینمایی، حرکت دوربین حرفه‌ای و کیفیت فیلم‌برداری واقعی",
            strengths = "یکی از برترین مدل‌های متن به ویدئوی دنیا با حرکت بسیار نرم و بدون اعوجاج",
            usageNotes = "در تب «متن به ویدئو» اجرا کنید.",
            pipelineKey = "hunyuan_video_13b"
        ),
        AiModelSpec(
            id = "cogvideox_15_i2v",
            name = "CogVideoX1.5-5B I2V (عکس به ویدئو دقیق)",
            repoId = "THUDM/CogVideoX1.5-5B-I2V",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۵ میلیاردی نسل ۱.۵ (5B)",
            sizeInfo = "بهینه‌سازی Sequential Offload + VAE Slicing",
            bestFor = "تبدیل عکس به ویدئو با حفظ بالای جزئیات و سرعت مناسب",
            strengths = "نسخه ارتقایافته ۱.۵ با کیفیت رنگ و حرکت بسیار پایدار",
            usageNotes = "در تب «عکس به ویدئو» فریم شروع را انتخاب کنید.",
            pipelineKey = "cogvideox_15_i2v"
        ),
        AiModelSpec(
            id = "ltx_video_13b",
            name = "LTX-Video 0.9.7 13B (نسخه سنگین و سریع)",
            repoId = "Lightricks/LTX-Video-0.9.7-distilled",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱۳ میلیاردی تقطیرشده (13B)",
            sizeInfo = "توزیع روی T4 x2 + VAE Tiling",
            bestFor = "ساخت سریع ویدئوهای باکیفیت از متن یا عکس در مراحل کم",
            strengths = "نسخه ۱۳ میلیاردی (بسیار قوی‌تر از نسخه ۲B قدیمی) با سرعت رندر بالا",
            usageNotes = "پشتیبانی هم‌زمان از متن به ویدئو و عکس به ویدئو.",
            pipelineKey = "ltx_video_13b"
        ),
        AiModelSpec(
            id = "wan_t2v",
            name = "Wan 2.1 T2V 1.3B (متن به ویدئو سبک)",
            repoId = "Wan-AI/Wan2.1-T2V-1.3B-Diffusers",
            category = GeneratorCategory.VIDEO,
            paramsBillion = "۱.۳ میلیاردی (1.3B)",
            sizeInfo = "مصرف ~۱۰ گیگ VRAM",
            bestFor = "تست سریع ایده‌های متن به ویدئو",
            strengths = "سرعت رندر بالا و پایداری کامل",
            usageNotes = "مدت ۳ تا ۵ ثانیه را انتخاب کنید.",
            pipelineKey = "wan_t2v"
        )
    )

    fun buildPythonScript(selectedModel: AiModelSpec, driveFolderId: String = ""): String {
        val cleanDriveId = driveFolderId.trim()
        val hasDrive = cleanDriveId.isNotEmpty()
        val isTextOnly = selectedModel.category == GeneratorCategory.TEXT

        val mediaLoaderBlock = when (selectedModel.pipelineKey) {
            "qwen_image_20b", "qwen_image_edit_20b" -> """
    from diffusers import DiffusionPipeline
    try:
        media_pipe = DiffusionPipeline.from_pretrained(
            MEDIA_SOURCE,
            torch_dtype=torch.bfloat16,
            device_map="balanced",
            max_memory={0: "13GiB", 1: "13GiB"}
        )
    except Exception:
        media_pipe = DiffusionPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
        media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()
    if hasattr(media_pipe, "enable_attention_slicing"):
        media_pipe.enable_attention_slicing("max")"""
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
            "flux1_lite_new" -> """
    from diffusers import FluxPipeline
    media_pipe = FluxPipeline.from_pretrained(
        MEDIA_SOURCE,
        torch_dtype=torch.float16
    )
    media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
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
            "wan_t2v_14b" -> """
    from diffusers import WanPipeline
    from diffusers.quantizers import PipelineQuantizationConfig
    quant_config = PipelineQuantizationConfig(
        quant_backend="bitsandbytes_4bit",
        quant_kwargs={"load_in_4bit": True, "bnb_4bit_quant_type": "nf4", "bnb_4bit_compute_dtype": torch.float16},
        components_to_quantize=["transformer"]
    )
    media_pipe = WanPipeline.from_pretrained(MEDIA_SOURCE, quantization_config=quant_config, torch_dtype=torch.float16)
    media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            "wan_t2v" -> """
    from diffusers import WanPipeline
    media_pipe = WanPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_model_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            "wan_i2v" -> """
    from diffusers import WanImageToVideoPipeline
    from diffusers.quantizers import PipelineQuantizationConfig
    quant_config = PipelineQuantizationConfig(
        quant_backend="bitsandbytes_4bit",
        quant_kwargs={"load_in_4bit": True, "bnb_4bit_quant_type": "nf4", "bnb_4bit_compute_dtype": torch.float16},
        components_to_quantize=["transformer"]
    )
    media_pipe = WanImageToVideoPipeline.from_pretrained(MEDIA_SOURCE, quantization_config=quant_config, torch_dtype=torch.float16)
    media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            "hunyuan_video_13b" -> """
    from diffusers import HunyuanVideoPipeline, HunyuanVideoTransformer3DModel
    from diffusers.quantizers import BitsAndBytesConfig as DiffusersBnBConfig
    q_cfg = DiffusersBnBConfig(load_in_4bit=True, bnb_4bit_quant_type="nf4", bnb_4bit_compute_dtype=torch.bfloat16)
    transformer = HunyuanVideoTransformer3DModel.from_pretrained(MEDIA_SOURCE, subfolder="transformer", quantization_config=q_cfg, torch_dtype=torch.bfloat16)
    media_pipe = HunyuanVideoPipeline.from_pretrained(MEDIA_SOURCE, transformer=transformer, torch_dtype=torch.float16)
    media_pipe.enable_sequential_cpu_offload()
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
            "ltx_video_13b" -> """
    from diffusers import LTXConditionPipeline, LTXPipeline
    try:
        media_pipe = LTXConditionPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    except Exception:
        media_pipe = LTXPipeline.from_pretrained(MEDIA_SOURCE, torch_dtype=torch.bfloat16)
    media_pipe.enable_sequential_cpu_offload()
    if hasattr(media_pipe, "enable_vae_tiling"):
        media_pipe.enable_vae_tiling()"""
            else -> """
    media_pipe = None"""
        }

        val driveDownloadSnippet = if (hasDrive) {
            val expectedSubfolder = selectedModel.repoId.replace("/", "__")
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
        raise RuntimeError("پوشه '$expectedSubfolder' در این مسیر گوگل درایو پیدا نشد!")
    print(f"📥 در حال دانلود مستقیم مدل به /tmp (ID: {target_folder_id})...")
    gdown.download_folder(id=target_folder_id, output=LOCAL_MODEL_DIR, quiet=False, use_cookies=False)

SELECTED_SOURCE = LOCAL_MODEL_DIR
"""
        } else {
            """
SELECTED_SOURCE = "${selectedModel.repoId}"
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
print("🚀 حالت اختصاصی تصویر/ویدئو: توزیع هوشمند روی هر دو گرافیک T4 x2 فعال است.")

def generate_llm(system_prompt: str, user_prompt: str, max_tokens: int = 600, disable_thinking: bool = False) -> str:
    return "این نوت‌بوک اختصاصیِ تصویر/ویدئو است."

media_pipe = None
def get_media_pipe():
    global media_pipe
    if media_pipe is not None:
        return media_pipe
    print(f"⏳ در حال بارگذاری توزیع‌شده موتور {ACTIVE_MODE_KEY} روی T4 x2...")$mediaLoaderBlock
    print(f"✅ موتور {ACTIVE_MODE_KEY} با بهینه‌سازی حافظه آماده شد!")
    return media_pipe
"""
        }

        return """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - Kaggle Dedicated Server
# مدل اختصاصی: ${selectedModel.name} (${selectedModel.paramsBillion})
# تنظیمات Kaggle: Accelerator = GPU T4 x2 | Internet = On
# ============================================================
import os
os.environ["PYTORCH_CUDA_ALLOC_CONF"] = "expandable_segments:True"

!pip install -q fastapi uvicorn python-multipart duckduckgo-search pillow gdown beautifulsoup4 accelerate bitsandbytes transformers diffusers sentencepiece protobuf peft imageio[ffmpeg]
!wget -q https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64 -O cloudflared && chmod +x cloudflared

import uuid, time, threading, subprocess, re, gc, torch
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
        JOBS[job_id]["message"] = "Loading model on T4 x2..."
        pipe = get_media_pipe()
        if pipe is None:
            raise RuntimeError("این نوت‌بوک اختصاصیِ مدل متنی است؛ لینک سرور عکس یا ویدئو را در کشوی اتصال وارد کنید.")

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
                if ACTIVE_MODE_KEY == "wan_i2v" and ref_path and ref_path.exists():
                    init_img = Image.open(ref_path).convert("RGB").resize((832, 480))
                    frames = pipe(image=init_img, prompt=prompt, num_frames=num_frames, num_inference_steps=steps, guidance_scale=cfg).frames[0]
                elif ACTIVE_MODE_KEY == "cogvideox_15_i2v" and ref_path and ref_path.exists():
                    init_img = Image.open(ref_path).convert("RGB").resize((768, 512))
                    frames = pipe(image=init_img, prompt=prompt, num_frames=49, num_inference_steps=steps, guidance_scale=6.0).frames[0]
                elif ACTIVE_MODE_KEY == "hunyuan_video_13b":
                    frames = pipe(prompt=prompt, width=768, height=512, num_frames=min(61, num_frames), num_inference_steps=max(20, steps)).frames[0]
                elif ACTIVE_MODE_KEY == "wan_t2v_14b":
                    frames = pipe(prompt=prompt, width=832, height=480, num_frames=num_frames, num_inference_steps=max(20, steps), guidance_scale=5.0).frames[0]
                elif ACTIVE_MODE_KEY == "ltx_video_13b":
                    frames = pipe(prompt=prompt, width=768, height=512, num_frames=num_frames, num_inference_steps=min(20, max(8, steps))).frames[0]
                else:
                    frames = pipe(prompt=prompt, width=768, height=512, num_frames=num_frames, num_inference_steps=steps, guidance_scale=cfg).frames[0]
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
                elif ACTIVE_MODE_KEY in ("flux1_kontext", "qwen_image_edit_20b") and ref_img is not None:
                    img = pipe(image=ref_img, prompt=prompt, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
                elif ACTIVE_MODE_KEY == "flux2_klein" and ref_img is not None:
                    img = pipe(image=ref_img, prompt=prompt, width=w, height=h, num_inference_steps=steps, guidance_scale=cfg, callback_on_step_end=on_step).images[0]
                elif ACTIVE_MODE_KEY == "qwen_image_20b":
                    img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=steps, true_cfg_scale=cfg, callback_on_step_end=on_step).images[0]
                elif ACTIVE_MODE_KEY == "sdxl_lightning_new":
                    img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=4, guidance_scale=0.0, callback_on_step_end=on_step).images[0]
                elif ACTIVE_MODE_KEY == "kolors_new":
                    img = pipe(prompt=prompt, width=w, height=h, num_inference_steps=steps, guidance_scale=cfg, generator=torch.Generator("cpu").manual_seed(42), callback_on_step_end=on_step).images[0]
                elif ACTIVE_MODE_KEY == "flux1_lite_new":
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
