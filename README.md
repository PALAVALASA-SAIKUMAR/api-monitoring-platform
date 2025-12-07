# API Monitoring & Observability Platform

This repository contains a complete API monitoring & observability solution built with:

- **Backend (collector)**: Spring Boot (Kotlin)
- **Client library**: Spring Boot (Kotlin) interceptor
- **Frontend (dashboard)**: Next.js (Node.js)
- **Databases**: Two separate MongoDB instances
- **Auth**: JWT-based login for the dashboard

The platform tracks API calls across multiple microservices, stores performance metrics, detects issues, and exposes them on a web dashboard.

---

## 1. High-Level Architecture

### Components
1. API Tracking Client (Kotlin)
2. Central Collector Service (Spring Boot + Kotlin)
3. Next.js Dashboard

---

## 2. Architecture Diagram

Clients → Tracking Client → Collector → (Logs DB + Metadata DB) ← Dashboard UI

---

## 3. Features
- API metrics tracking
- Rate limiter with configurable limits
- Dual MongoDB connections
- Alert detection (slow, 5xx, rate-limit-hit)
- Incident management with optimistic locking
- Logs explorer + widgets on dashboard

(Full details in docs/api-contract.md)
