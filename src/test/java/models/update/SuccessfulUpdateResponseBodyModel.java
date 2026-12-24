package models.update;

public record SuccessfulUpdateResponseBodyModel
        (Integer id,String username, String firstName, String lastName, String email, String remoteAddr) {}
