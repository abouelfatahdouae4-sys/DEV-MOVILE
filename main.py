from fastapi import FastAPI
from pydantic import BaseModel
import uvicorn

app = FastAPI()

class User(BaseModel):
    name: str
    firstName: str
    age: int
    weight: float
    height: float
    gender: str

@app.post("/register")
async def register_user(user: User):
    # Calcul du BMI (IMC)
    height_m = user.height / 100
    bmi = user.weight / (height_m * height_m)

    # Conseil simple
    if bmi < 18.5:
        advice = "Poids insuffisant. Pensez à augmenter votre apport calorique."
    elif bmi < 25:
        advice = "Poids normal. Continuez ainsi !"
    else:
        advice = "Surpoids. Une alimentation équilibrée et du sport sont recommandés."

    return {
        "status": "success",
        "bmi": f"{bmi:.2f}",
        "advice": advice
    }

@app.get("/")
async def root():
    return {"message": "Serveur SmartNutrition opérationnel"}

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
