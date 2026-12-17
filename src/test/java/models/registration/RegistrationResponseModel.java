package models.registration;

public record RegistrationResponseModel(String username, String password,
                                        String firstName, String lastName,
                                        String email, String remoteAddr, int id) { }
