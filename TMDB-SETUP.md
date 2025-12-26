# TMDB API Setup

This application uses The Movie Database (TMDB) API to fetch movie posters and descriptions.

## Getting Your API Key

1. Go to https://www.themoviedb.org/
2. Create a free account (or login if you have one)
3. Go to Settings > API
4. Request an API key (choose "Developer" option)
5. Fill out the form (you can use "Personal/Educational" for the application type)
6. Copy your API Key (v3 auth)

## Configure the Application

Edit `src/main/resources/application.properties` and replace:

```properties
tmdb.api.key=YOUR_TMDB_API_KEY_HERE
```

With your actual API key:

```properties
tmdb.api.key=your_actual_api_key_here
```

## Running the Application

After setting up your API key:

1. Make sure MariaDB is running and the `videoclub` database exists
2. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will automatically fetch movie posters and descriptions from TMDB when it initializes the database.
