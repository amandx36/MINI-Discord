# 🎧 MINI Discord — Full Stack Real-Time Chat App

Welcome to **MINI Discord**, a full-stack real-time chat application inspired by Discord.  
It’s built completely from scratch using **React + Spring Boot + MongoDB**, and it runs locally or via Docker in one command.

🌐 **Live Demo:** [amandeepminidiscord.netlify.app](https://amandeepminidiscord.netlify.app/)  
⚙️ **Backend (Render):** https://backendminidiscord.onrender.com  
👤 **Author:** Aman Deep (https://github.com/amandx36)

---

## 🚀 Tech Stack
- **Frontend:** React + Vite + WebSocket  
- **Backend:** Spring Boot (Java 17)  
- **Database:** MongoDB  
- **Deployment:** Netlify (Frontend) + Render (Backend) + Docker (Local setup)

---

## ✨ Features
✅ Real-time messaging using WebSocket  
✅ MongoDB integration for message persistence  
✅ Clean, modern UI built with React  
✅ Dockerized setup — run entire project in one command  
✅ Fully deployed and publicly accessible

---

## 🐳 Run Locally Using Docker

### 🧩 Requirements
Make sure you have installed:
- [Docker](https://docs.docker.com/get-docker/)
- [Docker Compose](https://docs.docker.com/compose/install/)

### ⚙️ Steps
```bash
# 1️⃣ Clone the repository
git clone https://github.com/amandx36/MINI-Discord.git
cd MINI-Discord

# 2️⃣ Build and run containers
docker compose up --build

# 3️⃣ Access the app
Frontend → http://localhost:3000  
Backend → http://localhost:8080  
MongoDB → mongodb://localhost:27018


🧱 Folder Structure
MINI-Discord/
│
├── Back-End/
│   ├── src/
│   ├── target/
│   ├── pom.xml
│   └── Dockerfile
│
├── Front-End/
│   ├── src/
│   ├── build/
│   ├── package.json
│   └── Dockerfile
│
├── docker-compose.yml
├── .gitignore
└── README.md


🧰 Manual Build (Optional)

Back-End

cd Back-End
mvn clean package

Front-End
cd Front-End
npm install
npm run build



Built with ❤️ by Aman Deep