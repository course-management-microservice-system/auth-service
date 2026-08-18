package com.nexusenroll.auth.api;

import com.nexusenroll.auth.db.UserRepository;
import com.nexusenroll.auth.db.entity.UserEntity;
import com.nexusenroll.auth.logic.AuthenticationManager;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/auth")
public class AuthResource {

    @Inject
    private AuthenticationManager authManager;

    @Inject
    private UserRepository repository;

    @POST
    @Path("/signup")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response signup(Map<String, String> payload) {
        try {
            // authManager.registerUser(payload.get("username"), payload.get("password"),
            // payload.get("role"));
            authManager.registerUser(
                    payload.get("email"),
                    payload.get("password"),
                    payload.get("firstName"),
                    payload.get("lastName"),
                    payload.get("role"),
                    payload.get("department"),
                    payload.get("advisorId"));
            return Response.ok("{\"message\": \"User created successfully\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Map<String, String> payload) {
        try {
            String token = authManager.authenticate(payload.get("username"), payload.get("password"));
            return Response.ok("{\"token\": \"" + token + "\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Invalid credentials\"}").build();
        }
    }

    @GET
    @Path("/allfaculty")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllFaculty() {
        try {
            List<UserEntity> faculty = repository.findAllFaculty();
            if (faculty == null || faculty.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(faculty).build();
        } catch (Exception e) {
            e.printStackTrace(); // or use a logger
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }
    }

    @GET
    @Path("/allusers")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        try {
            List<UserEntity> faculty = repository.findAll();
            if (faculty == null || faculty.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(faculty).build();
        } catch (Exception e) {
            e.printStackTrace(); // or use a logger
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }
    }

    @PATCH
    @Path("/update/{userId}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateUserStatus(
            @PathParam("userId") String userId,
            UpdateStatusRequest request) {

        try {
            UserEntity user = repository.updateUserStatus(userId, request.getStatus());

            if (user == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"User not found\"}")
                        .build();
            }

            return Response.ok(user).build();

        } catch (Exception e) {
            e.printStackTrace();

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    @GET
    @Path("/active/count")
    @Produces(MediaType.APPLICATION_JSON)
    public Response countActiveUsers() {
        try {
            long count = repository.countActiveUsers();

            return Response.ok(
                    "{\"count\":" + count + "}").build();

        } catch (Exception e) {
            e.printStackTrace();

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    @GET
    @Path("/search")
    // @Secured(roles = {"ADMIN"}) // Optional: Restrict to Admin inter-service
    // calls
    public Response getUserIdByEmail(@QueryParam("email") String email) {
        if (email == null || email.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Email parameter is required.\"}")
                    .build();
        }

        try {
            UserEntity user = repository.findByEmail(email.trim());

            if (user == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"User not found with email: " + email + "\"}")
                        .build();
            }

            // Return a simple JSON object expected by the Enrollment Service client
            String jsonResponse = "{\"userId\": \"" + user.getUserId() + "\"}";

            return Response.ok(jsonResponse).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

}