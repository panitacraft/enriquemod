package com.panita.enriquecraft.vote.message;

/**
 * The player-facing text of the vote module, in Spanish. The administrator can change any of it in the messages file.
 */
public final class VoteMessages {

    private VoteMessages() {
    }

    public static final class Command {
        public static final String VOTE_DESCRIPTION = "Vota por un equipo con una puntuación del 1 al 5";
        public static final String VOTES_DESCRIPTION = "Administra la votación de los equipos";
        public static final String LEADERBOARD_DESCRIPTION = "Muestra la puntuación de los equipos, de mayor a menor";
        public static final String LIST_DESCRIPTION = "Muestra quién votó, su puntuación y la fecha de cada voto";
        public static final String REVOKE_DESCRIPTION = "Elimina los votos de un jugador, o solo el de un equipo";
        public static final String OPEN_DESCRIPTION = "Abre la votación";
        public static final String CLOSE_DESCRIPTION = "Cierra la votación";
        public static final String RESET_DESCRIPTION = "Borra los votos para empezar una ronda nueva";

        private Command() {
        }
    }

    public static final class Ballot {
        /** {score} is the points and {team} the name of the team. */
        public static final String CONFIRM = "Vas a dar <bold>{score}</bold> punto(s) a <bold>{team}</bold>. No podrás cambiarlo. Escribe <white>confirmo</white> en el chat para enviar tu voto o <white>cancelar</white> para anularlo.";
        public static final String DONE = "Has dado <bold>{score}</bold> punto(s) a <bold>{team}</bold>. ¡Gracias por votar!";
        public static final String CANCELLED = "Tu voto para <bold>{team}</bold> se ha cancelado. Puedes volver a votar cuando quieras.";
        public static final String CLOSED = "La votación no está abierta.";
        public static final String NO_TEAM = "No existe el equipo <bold>{team}</bold>.";
        public static final String OWN_TEAM = "No puedes votar por tu propio equipo.";
        public static final String ALREADY_VOTED = "Ya has votado por <bold>{team}</bold>. Solo se puede votar una vez por equipo.";

        private Ballot() {
        }
    }

    public static final class Leaderboard {
        /** {state} is whether the voting is open. */
        public static final String HEADER = "<gold><bold>Puntuación de los equipos</bold></gold> <gray>({state})</gray>";
        /** {place} is the position, {points} the total, {votes} how many votes and {average} the points of an average vote. */
        public static final String ROW = "<gray>{place}.</gray> {team} <dark_gray>»</dark_gray> <green>{points} punto(s)</green> <gray>({votes} voto(s), media {average})</gray>";
        public static final String EMPTY = "Todavía no hay equipos.";
        public static final String OPEN = "votación abierta";
        public static final String CLOSED = "votación cerrada";

        private Leaderboard() {
        }
    }

    public static final class Listing {
        public static final String HEADER = "<gold><bold>Votos ({count})</bold></gold> <gray>(página {page} de {pages})</gray>";
        /** {date} is when the player confirmed the vote, in the time zone of the server. */
        public static final String ROW = "<gray>{date}</gray> <white>{player}</white> <dark_gray>»</dark_gray> {team}<gray>:</gray> <green>{score}</green>";
        public static final String EMPTY = "No hay votos que mostrar.";
        public static final String BAD_PAGE = "La página <bold>{page}</bold> no existe: solo hay {pages}.";

        private Listing() {
        }
    }

    public static final class Admin {
        public static final String OPENED = "La votación está abierta.";
        public static final String CLOSED = "La votación está cerrada. Los votos se conservan.";
        public static final String ALREADY_OPEN = "La votación ya estaba abierta.";
        public static final String ALREADY_CLOSED = "La votación ya estaba cerrada.";
        public static final String REVOKED = "Se han eliminado <bold>{count}</bold> voto(s) de <bold>{player}</bold>. Puede volver a votar.";
        public static final String NOTHING_TO_REVOKE = "No hay votos de <bold>{player}</bold> que eliminar.";
        public static final String RESET_CONFIRM = "Se borrarán <bold>{count}</bold> voto(s) y se cerrará la votación. Usa <white>/votes reset confirmar</white> para continuar.";
        public static final String RESET = "Ronda nueva lista, sin votos y cerrada. Usa <white>/votes open</white> para abrir la votación.";
        public static final String RESET_FAILED = "No se pudo guardar una copia de la ronda, así que no se ha borrado nada. Revisa la consola.";

        private Admin() {
        }
    }
}
