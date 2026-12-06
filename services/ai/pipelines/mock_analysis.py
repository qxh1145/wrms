import time

def analyze(request):
    started = time.perf_counter()
    images = []
    for image in request.images:
        images.append({
            "imageId": image.imageId,
            "filter": {"invalid": False, "reason": None},
            "labels": [
                {"name": "waste", "confidence": 0.920},
                {"name": "hazard", "confidence": 0.810},
            ],
            "fingerprint": {
                "value": image.fingerprint,
                "version": image.fingerprintVersion,
            },
        })

    target_groups = []
    if request.comparisonGroups:
        group = request.comparisonGroups[0]
        target_groups.append({"groupId": group.groupId, "score": 0.875})

    return {
        "modelVersion": "mock-ai-1.0",
        "processingTimeMs": max(1, int((time.perf_counter() - started) * 1000)),
        "images": images,
        "report": {
            "suggestedPriority": "HIGH",
            "wasteTypes": ["construction_waste"],
            "targetGroups": target_groups,
        },
    }
