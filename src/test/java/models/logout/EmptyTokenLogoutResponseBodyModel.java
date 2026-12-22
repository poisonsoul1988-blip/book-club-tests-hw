package models.logout;

import java.util.List;

public record EmptyTokenLogoutResponseBodyModel (List<String> refresh) {}
