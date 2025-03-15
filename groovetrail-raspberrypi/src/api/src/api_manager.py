from fastapi import FastAPI

app = FastAPI()

@app.get("/status")
def get_status():
    return {"status": "online"}

@app.post("/config")
def update_config(config: dict):
    print("Received new config:", config)
    return {"status": "config updated"}
