import json
from fastapi import FastAPI, HTTPException

app = FastAPI()

with open("medicines.json", "r") as file:
    medicines_list = json.load(file)

def search_medicines(query: str, data: list) -> list:
    query = query.lower().strip()
    query_words = query.split()
    ranked_results = []

    for item in data:
        item_lower = item.lower()
        score = 0

        if item_lower == query:
            score += 100
        elif item_lower.startswith(query):
            score += 50
        elif query in item_lower:
            score += 20

        matched_words = 0
        for qw in query_words:
            if any(w.startswith(qw) for w in item_lower.split()):
                matched_words += 2
            elif qw in item_lower:
                matched_words += 1

        if matched_words == len(query_words) and len(query_words) > 1:
            score += 10

        score += matched_words

        if score > 0:
            final_score = score - (len(item) * 0.01)
            ranked_results.append({
                "medicine_name": item,
                "search_score": round(final_score, 2)
            })

    return sorted(ranked_results, key=lambda x: x["search_score"], reverse=True)[:50]

@app.get("/search")
async def search(q: str = ""):
    if not q.strip():
        return {"results": []}
    try:
        final_results = search_medicines(q, medicines_list)
        return {"results": final_results}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
