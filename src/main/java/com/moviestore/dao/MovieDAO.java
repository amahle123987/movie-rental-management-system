package com.moviestore.dao;

import com.moviestore.model.Movie;
import com.moviestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    public void addMovie(Movie movie) throws SQLException {
        String sql = "INSERT INTO movie_t (title, genre, release_year, rating, duration) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, movie.getTitle());
            ps.setString(2, movie.getGenre());
            ps.setInt(3, movie.getReleaseYear());
            ps.setString(4, movie.getRating());
            ps.setInt(5, movie.getDuration());
            ps.executeUpdate();
        }
    }

    public void updateMovie(Movie movie) throws SQLException {
        String sql = "UPDATE movie_t SET genre = ?, release_year = ?, rating = ?, duration = ? WHERE title = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, movie.getGenre());
            ps.setInt(2, movie.getReleaseYear());
            ps.setString(3, movie.getRating());
            ps.setInt(4, movie.getDuration());
            ps.setString(5, movie.getTitle());
            ps.executeUpdate();
        }
    }

    public void deleteMovie(String title) throws SQLException {
        String sql = "DELETE FROM movie_t WHERE title = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.executeUpdate();
        }
    }

    public List<Movie> getAllMovies() throws SQLException {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movie_t";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                movies.add(new Movie(
                    rs.getString("title"),
                    rs.getString("genre"),
                    rs.getInt("release_year"),
                    rs.getString("rating"),
                    rs.getInt("duration")
                ));
            }
        }
        return movies;
    }
}