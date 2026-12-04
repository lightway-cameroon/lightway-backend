package cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser;

import cm.lightway.utilisateurs.user.application.UserDetails;

public record DeleteUserOutput(boolean applied, UserDetails user) {
}
