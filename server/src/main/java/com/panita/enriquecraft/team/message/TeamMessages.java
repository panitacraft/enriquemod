package com.panita.enriquecraft.team.message;

/**
 * The player-facing text of the team module, in Spanish. The administrator can change any of it in the messages file.
 */
public final class TeamMessages {

    private TeamMessages() {
    }

    public static final class Command {
        public static final String TEAM_DESCRIPTION = "Crea y administra equipos";
        public static final String CREATE_DESCRIPTION = "Crea un equipo con su id y su nombre";
        public static final String DELETE_DESCRIPTION = "Elimina un equipo";
        public static final String ADD_DESCRIPTION = "Añade un jugador a un equipo";
        public static final String REMOVE_DESCRIPTION = "Quita un jugador de un equipo";
        public static final String INFO_DESCRIPTION = "Muestra los datos de un equipo";
        public static final String LIST_DESCRIPTION = "Lista los equipos";
        public static final String SET_DESCRIPTION = "Cambia los datos de un equipo";
        public static final String SET_NAME_DESCRIPTION = "Cambia el nombre de un equipo";
        public static final String SET_TEXT_DESCRIPTION = "Cambia la descripción de un equipo";
        public static final String SET_COLOR_DESCRIPTION = "Cambia el color de un equipo";
        public static final String SET_PRANK_DESCRIPTION = "Cambia el nivel de prank de un equipo";
        public static final String SET_BASE_DESCRIPTION = "Define o quita la base de un equipo, en el Overworld";
        public static final String CHAT_DESCRIPTION = "Envía un mensaje al chat de tu equipo sin cambiar de canal";
        public static final String TEAMS_DESCRIPTION = "Muestra los equipos del servidor";
        public static final String TEAMS_VIEW_DESCRIPTION = "Muestra un equipo: su nombre, emblema, descripción, nivel de prank y miembros";
        public static final String TEAMS_LIST_DESCRIPTION = "Lista los equipos del servidor";

        private Command() {
        }
    }

    public static final class Result {
        /** {name} is the team and {emblem} the id its emblem must have on the website. */
        public static final String CREATED = "Equipo <bold>{name}</bold> creado. Su emblema en la web debe tener el id <bold>{emblem}</bold>.";
        public static final String DELETED = "Equipo <bold>{id}</bold> eliminado.";
        public static final String ADDED = "<bold>{player}</bold> se ha añadido al equipo <bold>{name}</bold>.";
        public static final String REMOVED = "<bold>{player}</bold> ya no está en el equipo <bold>{name}</bold>.";
        public static final String NAME_SET = "El equipo <bold>{id}</bold> ahora se llama <bold>{name}</bold>.";
        public static final String TEXT_SET = "Se ha cambiado la descripción del equipo <bold>{name}</bold>.";
        /** {color} is the color written in its own color. */
        public static final String COLOR_SET = "El color del equipo <bold>{name}</bold> ahora es {color}.";
        public static final String PRANK_SET = "El equipo <bold>{name}</bold> ahora muestra el nivel de prank <bold>{level}</bold>.";
        /** {position} is the coordinates of the base, which is in the Overworld. */
        public static final String BASE_SET = "La base del equipo <bold>{name}</bold> ahora está en {position} (Overworld).";
        public static final String BASE_CLEARED = "Se ha quitado la base del equipo <bold>{name}</bold>.";
        public static final String BASE_WRONG_DIMENSION = "Para usar tu posición debes estar en el Overworld; indica las coordenadas si estás en otra dimensión.";
        public static final String NO_TEAM ="No existe el equipo <bold>{id}</bold>.";
        public static final String EXISTS = "Ya existe un equipo con el id <bold>{id}</bold>.";
        public static final String BAD_ID = "El id debe tener de 2 a 24 caracteres: letras minúsculas, números y guiones bajos.";
        public static final String BAD_NAME = "El nombre debe tener de 1 a 32 caracteres, sin símbolos de formato.";
        public static final String BAD_TEXT = "La descripción es demasiado larga (máximo 256 caracteres).";
        public static final String BAD_COLOR = "El color debe ser un código hexadecimal de seis dígitos, como #ff8800.";
        public static final String BAD_PRANK = "No existe el nivel de prank <bold>{level}</bold>.";
        public static final String UNKNOWN_PLAYER = "<bold>{player}</bold> no es un jugador de este servidor.";
        public static final String ALREADY_MEMBER = "<bold>{player}</bold> ya está en el equipo <bold>{name}</bold>.";
        public static final String IN_OTHER_TEAM = "<bold>{player}</bold> ya está en el equipo <bold>{name}</bold>; debe salir de él primero.";
        public static final String NOT_MEMBER = "<bold>{player}</bold> no está en el equipo <bold>{name}</bold>.";

        private Result() {
        }
    }

    public static final class Info {
        public static final String HEADER = "<gold><bold>{name}</bold></gold> <gray>(id {id})</gray>";
        public static final String TEXT = "<gray>Descripción:</gray> {text}";
        public static final String COLOR = "<gray>Color:</gray> {color}";
        public static final String PRANK = "<gray>Nivel de prank:</gray> {level}";
        /** {position} is the coordinates of the base in the Overworld, or the text for no base. */
        public static final String BASE = "<gray>Base (Overworld):</gray> {position}";
        public static final String EMBLEM = "<gray>Emblema en la web:</gray> {emblem}";
        public static final String MEMBERS = "<gray>Miembros ({count}):</gray> {members}";
        public static final String NONE = "<dark_gray>ninguno</dark_gray>";
        public static final String LIST_HEADER = "<gray>Equipos ({count}):</gray>";
        public static final String LIST_ENTRY = " <gray>-</gray> {name} <dark_gray>(id {id}, {count} miembros)</dark_gray>";
        public static final String LIST_EMPTY = "Todavía no hay equipos.";

        private Info() {
        }
    }

    /** The screen that shows a team in full, to every player. */
    public static final class View {
        public static final String FIELD_PRANK = "<white>Nivel de Pranks:";
        /** {count} is how many players the team has. */
        public static final String MEMBERS = "<white>Miembros ({count}):";
        public static final String NO_MEMBERS = "<dark_gray>Todavía no tiene miembros";
        public static final String ONLINE = "<green>En línea";
        public static final String OFFLINE = "<gray>Desconectado";
        public static final String MEMBER_PROFILE = "ver su perfil";

        private View() {
        }
    }

    public static final class Chat {
        /**
         * A line of the team chat, after the head of the sender. {emblem} is the emblem of the team and {prank} its prank level, each
         * with the space after it; {sender} is the name in the color of the team, {emblems} the emblems the sender chose (each with a
         * space before it) and {message} what they wrote, in the color of the team.
         */
        public static final String FORMAT = "{emblem}{prank}{sender}{emblems} <dark_gray>»</dark_gray> {message}";
        public static final String NOT_IN_TEAM = "No perteneces a ningún equipo.";

        private Chat() {
        }
    }
}
