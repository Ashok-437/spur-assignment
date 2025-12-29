Spur – AI Live Chat Support Agent

A small end-to-end web application that simulates a customer support live chat, where an AI agent answers user questions using a real LLM API.
This project was built as part of Spur’s Founding Full-Stack Engineer take-home assignment.

The focus of this implementation is correctness, robustness, clean architecture, and realistic product behavior, rather than visual polish.

Features :

⦁	Live chat UI with User / AI message separation.

⦁	Persistent conversations & messages

⦁	Real LLM integration (OpenAI)

⦁	Session-based chat history

⦁	Production-safe secret management


Tech Stack:

⦁	Backend : Spring Boot (Java), REST API, JPA, PostgreSQL

⦁	Frontend : React.js, Fetch-based API integration

⦁	AI / LLM : OpenAI API, Model: gpt-4.1-mini


Technology Choice Note :

While the assignment suggested Node.js + TypeScript, I chose Spring Boot for the backend.

I am highly proficient in Spring Boot, and given the time-boxed nature of this assignment, I optimized for execution quality and completeness rather than switching stacks. This allowed me to focus on:

Clean layering and separation of concerns

Robust persistence and session handling

Error-resilient LLM integration

Production-style configuration and safety

I am comfortable working with TypeScript and JavaScript and have experience building backend services in that ecosystem.


Prerequisites: Java 17+, Node.js 18+, PostgreSQL, OpenAI API key.


1️⃣ Clone the repository

React js project : git clone https://github.com/Ashok-437/ai-chat-ui.git

SpringBoot project : git clone https://github.com/Ashok-437/spur-assignment.git

2️⃣ Configure Environment Variables

->Better to Open in a IDE like eclipe, intilij idea or VScode

->Create a .env file (local development only)

-------------------------------------------------> 

DB_URL=jdbc:postgresql://localhost:5432/ai_chat_db

DB_USERNAME=postgres

DB_PASSWORD=postgres

OPENAI_API_KEY=sk-xxxxxxx

------------------------------------------------->

3️⃣ Database Setup

->Create a DB like (ai_chat_db) this should be used along with postgres url for backend

->Tables are automatically created via JPA on startup


4️⃣ Run the Backend

->cd ai-chat-agent

->./mvnw spring-boot:run


5️⃣ Frontend Setup (React)

->cd ai-chat-ui

->npm install

->npm start



Backend Structure : 


-> controller/   → HTTP API layer

-> service/      → Business logic & LLM orchestration

-> repository/   → Persistence layer

-> entity/        → JPA entities

-> dto/          → API request/response contracts

-> config/       → Application & OpenAI configuration



LLM Integration Details


Provider: OpenAI

Model: gpt-4.1-mini


System prompt: 

->“You are a helpful support agent for a small e-commerce store. Answer clearly and concisely.”

->FAQ/domain knowledge is injected to improve reliability

->Recent conversation history is included for context



Final Notes

This project is intended to reflect how I would build a small but real, shippable feature:

->Clear structure

->Sensible trade-offs

->Production-safe configuration

->Extensible design for future channels (WhatsApp, Instagram, etc.)


