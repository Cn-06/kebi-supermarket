import json, requests, time, os, sys
from datetime import datetime

# ===== 配置 =====
# 去 https://klingai.kuaishou.com 注册 -> 开发者中心 -> API管理 -> 创建应用
# 把下面两个填进去
ACCESS_KEY = os.environ.get("KLING_ACCESS_KEY", "")
SECRET_KEY = os.environ.get("KLING_SECRET_KEY", "")

BASE_URL = "https://api.klingai.com"

if not ACCESS_KEY or not SECRET_KEY:
    print("请先设置环境变量：")
    print("  set KLING_ACCESS_KEY=你的AccessKey")
    print("  set KLING_SECRET_KEY=你的SecretKey")
    print("获取方式：https://klingai.kuaishou.com -> 开发者中心 -> API管理")
    sys.exit(1)

def gen_sign(method, path, params=None, body=""):
    """生成 Kling API 签名"""
    import hmac, hashlib, base64
    timestamp = str(int(time.time()))
    string_to_sign = method + "\n" + path + "\n"
    if params:
        query = "&".join(f"{k}={v}" for k, v in sorted(params.items()))
        string_to_sign += query
    string_to_sign += "\n" + timestamp + "\n"
    if body:
        string_to_sign += json.dumps(body, separators=(",", ":"), ensure_ascii=False)
    sign = hmac.new(SECRET_KEY.encode(), string_to_sign.encode(), hashlib.sha256).digest()
    signature = base64.b64encode(sign).decode()
    return timestamp, signature

def text2video(prompt, duration=5, cfg=0.5):
    """文生视频"""
    path = "/v1/videos/text2video"
    body = {
        "model_name": "kling-v1",
        "prompt": prompt,
        "duration": duration,
        "cfg_score": cfg,
        "mode": "std"
    }
    timestamp, sig = gen_sign("POST", path, body=body)
    headers = {
        "Content-Type": "application/json",
        "AccessKey": ACCESS_KEY,
        "Signature": sig,
        "Timestamp": timestamp
    }
    r = requests.post(BASE_URL + path, json=body, headers=headers)
    return r.json()

def query_task(task_id):
    """查询任务状态"""
    path = f"/v1/videos/{task_id}"
    ts, sig = gen_sign("GET", path)
    headers = {
        "AccessKey": ACCESS_KEY,
        "Signature": sig,
        "Timestamp": ts
    }
    r = requests.get(BASE_URL + path, headers=headers)
    return r.json()

if __name__ == "__main__":
    prompt = sys.argv[1] if len(sys.argv) > 1 else "一只猫在弹钢琴"
    print("[可灵] 开始生成视频...")
    result = text2video(prompt)
    print(json.dumps(result, indent=2, ensure_ascii=False))

    if result.get("code") == 0:
        task_id = result["data"]["task_id"]
        print(f"\n[任务ID] {task_id}")
        print("[等待生成]", end="")
        while True:
            time.sleep(5)
            status = query_task(task_id)
            print(".", end="", flush=True)
            data = status.get("data", {})
            if data.get("task_status") == "succeeded":
                print("\n[完成!]")
                for v in data.get("videos", []):
                    print(f"  视频: {v.get('url')}")
                break
            elif data.get("task_status") in ("failed",):
                print(f"\n[失败] {data.get('message', '')}")
                break
    else:
        print(f"\n[错误] {result.get('message', '')}")