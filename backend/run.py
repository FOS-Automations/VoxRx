import json
from fastapi import FastAPI, HTTPException

app = FastAPI()

with open("medicines.json", "r") as file:
    medicines_list = json.load(file)

def search_medicines(query: str, data: list) -> list:
    query_words = set(query.lower().split())
    ranked_results = []

    for item in data:
        item_lower = item.lower()
        score = sum(1 for word in query_words if word in item_lower)

        if score > 0:
            ranked_results.append({
                "medicine_name": item,
                "search_score": score
            })

    return sorted(ranked_results, key=lambda x: x["search_score"], reverse=True)[:50]

@app.get("/search")
async def search(q: str = ""):
    if not q:
        return {"results": []}
    try:
        final_results = search_medicines(q, medicines_list)
        return {"results": final_results}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
