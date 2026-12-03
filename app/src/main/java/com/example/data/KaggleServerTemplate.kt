package com.example.data

object KaggleServerTemplate {
    val FASTAPI_PYTHON_CODE = """
# ============================================================
# استودیو هوشمند همراه (Mobile AI Studio) - Kaggle FastAPI Server
# اجرا روی Kaggle Notebook با شتاب‌دهنده GPU T4 x2 و اینترنت روشن
# ============================================================
# !pip install -q fastapi uvicorn python-multipart duckduckgo-search pillow
# !wget -q https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64 -O cloudflared && chmod +x cloudflared

import os, uuid, time, threading, subprocess, re
from pathlib import Path
from typing import Optional, List
from fastapi import FastAPI, UploadFile, File, Form, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
from pydantic import BaseModel

OUTPUT_DIR = Path("/kaggle/working/outputs")
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

app = FastAPI(title="Mobile AI Studio Backend")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

JOBS = {}

class ChatRequest(BaseModel):
    message: str
    web_search: bool = False
    history: Optional[List[dict]] = None

class TranslateRequest(BaseModel):
    prompt: str
    target: str = "flux_generate"  # flux_generate | flux_edit | video

@app.get("/health")
def health():
    return {
        "status": "ok",
        "gpu": "GPU T4 x2",
        "vram": "30GB VRAM",
        "ram": "30GB RAM",
        "outputs_count": len(list(OUTPUT_DIR.glob("*")))
    }

@app.post("/chat")
def chat(req: ChatRequest):
    sources = []
    context = ""
    if req.web_search:
        try:
            from duckduckgo_search import DDGS
            with DDGS() as ddgs:
                results = list(ddgs.text(req.message, max_results=4))
            for r in results:
                sources.append(r.get("href", ""))
                context += f"- {r.get('title', '')}: {r.get('body', '')}\n"
        except Exception as e:
            context = f"(Web search error: {e})"
    # مدل LLM دلخواه خود (مانند Qwen2.5 یا Llama-3) را اینجا متصل کنید:
    reply = f"پاسخ سرور ابری Kaggle به پیام شما:\n{req.message}"
    if context:
        reply += f"\n\nنتایج جستجوی زنده وب:\n{context}"
    return {"reply": reply, "web_search_used": req.web_search, "sources": sources}

@app.post("/translate-prompt")
def translate_prompt(req: TranslateRequest):
    # مترجم پرامپت فارسی به انگلیسی حرفه‌ای (مدل LLM محلی خود را اینجا قرار دهید)
    style_hint = {
        "flux_generate": "cinematic lighting, ultra detailed, 8k photorealistic composition",
        "flux_edit": "seamless natural edit, preserve original lighting and identity",
        "video": "smooth cinematic camera motion, 24fps, consistent temporal flow"
    }.get(req.target, "high quality detailed scene")
    return {
        "prompt": f"{req.prompt}, {style_hint}",
        "target": req.target
    }

def _run_job(job_id: str, mode: str, prompt: str, max_dim: int, steps: int, cfg: float, duration: int, aspect_ratio: str, ref_path: Optional[Path]):
    try:
        JOBS[job_id]["status"] = "running"
        for p in [15, 40, 70, 92]:
            JOBS[job_id]["progress"] = p
            JOBS[job_id]["message"] = f"Processing {mode} ({p}%)..."
            time.sleep(1.5)

        ext = "mp4" if mode == "video" else "png"
        out_file = OUTPUT_DIR / f"{job_id}.{ext}"
        # اینجا خروجی واقعی پایپ‌لاین Flux / Wan2.1 / CogVideoX را در out_file ذخیره کنید
        JOBS[job_id]["status"] = "completed"
        JOBS[job_id]["progress"] = 100
        JOBS[job_id]["output_file"] = out_file.name
        JOBS[job_id]["result_url"] = f"/video/{job_id}" if mode == "video" else f"/image/{job_id}"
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

    JOBS[job_id] = {"job_id": job_id, "mode": mode, "status": "queued", "progress": 0, "message": "Queued on GPU"}
    threading.Thread(
        target=_run_job,
        args=(job_id, mode, prompt, max_dim, steps, cfg, duration, aspect_ratio, ref_path),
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
    for ext in ("png", "jpg", "jpeg", "webp"):
        f = OUTPUT_DIR / f"{job_id}.{ext}"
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
        if f.name.startswith("ref_"):
            continue
        ext = f.suffix.lower()
        if ext in (".png", ".jpg", ".jpeg", ".webp", ".mp4", ".webm"):
            is_vid = ext in (".mp4", ".webm")
            items.append({
                "id": f.stem,
                "filename": f.name,
                "type": "video" if is_vid else "image",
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

# برای اجرا در نوت‌بوک Kaggle:
# import uvicorn
# threading.Thread(target=lambda: uvicorn.run(app, host="0.0.0.0", port=8000), daemon=True).start()
# proc = subprocess.Popen(["./cloudflared", "tunnel", "--url", "http://127.0.0.1:8000"], stderr=subprocess.PIPE, text=True)
# for line in proc.stderr:
#     m = re.search(r"https://[a-zA-Z0-9-]+\.trycloudflare\.com", line)
#     if m:
#         print("Tunnel URL:", m.group(0))
#         break
""".trimIndent()
}
