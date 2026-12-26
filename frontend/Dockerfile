# Stage 1: Build the React app
FROM node:24-alpine AS build
WORKDIR /app

# Install dependencies
COPY package.json package-lock.json ./
RUN npm ci

# Copy source code and build
COPY . .
# Vite embeds this public URL into the JS bundle during the build.
ARG VITE_API_URL=http://localhost:8080
RUN test -n "$VITE_API_URL" && npm run build

# Stage 2: Serve the build with Nginx
FROM nginx:stable-alpine
WORKDIR /usr/share/nginx/html

# Remove default Nginx config and add our own
RUN rm /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/

# Copy built static files from the build stage
COPY --from=build /app/dist .

# Expose port 8080 and start Nginx
EXPOSE 8080
CMD ["nginx", "-g", "daemon off;"]
