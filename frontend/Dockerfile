# syntax=docker/dockerfile:1
#
# Frontend image: the Angular production build (one folder per language) served by nginx, which
# also forwards /api to the backend, so the browser sees a single origin (no CORS).
#
#   docker build -t gep-frontend frontend

FROM node:24-alpine AS build
WORKDIR /workspace
# Dependencies first: this layer is cached until package-lock.json changes
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci
COPY . .
# Builds dist/gep/browser/en and dist/gep/browser/es (base href /en/ and /es/)
RUN npm run build

FROM nginx:1.29-alpine
COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY nginx/security-headers.conf /etc/nginx/snippets/security-headers.conf
COPY --from=build /workspace/dist/gep/browser/ /usr/share/nginx/html/
EXPOSE 80
