# Next.js frontend (JavaScript). No local Node install needed.
FROM node:20-alpine
WORKDIR /app

# Install dependencies first for better layer caching.
COPY package.json ./
RUN npm install

# Copy the rest of the frontend source and build.
COPY . .
RUN npm run build

EXPOSE 3000
CMD ["npm", "run", "start"]
