# Stage 1: Build the React App
FROM node:18-alpine as build
WORKDIR /app
COPY package.json .
RUN npm install
COPY . .
RUN npm run build

# Stage 2: Serve the App using a lightweight static server
FROM node:18-alpine
WORKDIR /app
# Install a simple static file server
RUN npm install -g serve
# Copy the 'build' folder from Stage 1
COPY --from=build /app/build ./build

# Run the server on port 3000
CMD ["serve", "-s", "build", "-l", "3000"]