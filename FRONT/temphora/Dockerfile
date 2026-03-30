# Stage 1: Build the Vue application
FROM node:20 AS build
WORKDIR /app

# Copy package files
COPY package*.json ./
RUN npm install

# Copy source and build
COPY . .
ARG VITE_MODE=production
RUN npm run build -- --mode $VITE_MODE

# Stage 2: Serve the application using dotnet-serve
# We use the .NET 9.0 SDK to have access to dotnet tools
FROM mcr.microsoft.com/dotnet/sdk:9.0 AS final
WORKDIR /app

# Install dotnet-serve globally
RUN dotnet tool install --global dotnet-serve
ENV PATH="$PATH:/root/.dotnet/tools"

# Copy the built files from the previous stage
COPY --from=build /app/dist ./dist

# Expose the frontend port
EXPOSE 80

# Start dotnet-serve
CMD ["dotnet-serve", "-d", "./dist", "-p", "80", "-a", "0.0.0.0"]
