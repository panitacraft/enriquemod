package com.panita.enriquecraft.core.message;

/**
 * Every player-visible text of the mod, in Spanish, grouped by feature. Vanilla clients cannot
 * resolve custom translation keys, so texts are sent as literal templates.
 * <p>
 * Templates accept text tags, {@code %placeholders%} and {@code {arguments}}; see {@link Message}.
 */
public final class Messages {

    private Messages() {
    }

    public static final class Command {
        public static final String PLAYERS_ONLY = "Este comando solo puede usarlo un jugador.";

        private Command() {
        }
    }

    public static final class Gui {
        public static final String PREVIOUS = "<green>◀ Página anterior";
        public static final String NEXT = "<green>Página siguiente ▶";
        public static final String CLOSE = "<red>Cerrar";
        public static final String BACK = "<yellow>Volver";
        public static final String PAGE_INDICATOR = "<gray>Página <white>{page}</white> de <white>{pages}</white>";
        public static final String EMPTY = "<gray>No hay nada que mostrar";
        public static final String SEARCH = "<yellow>Buscar";
        public static final String CONFIRM = "<green>Confirmar";
        public static final String CANCEL = "<yellow>Cancelar";
        public static final String FILTER = "<yellow>Filtrar";
        public static final String FILTER_NONE = "<gray>Sin filtro";
        public static final String ARRANGE = "<yellow>Reordenar";
        public static final String ARRANGE_ON = "<green>Activado";
        public static final String ARRANGE_OFF = "<gray>Desactivado";
        public static final String ARRANGE_LORE = "<gray>Levanta una entrada con un clic y colócala en el lugar de otra.";
        public static final String TOGGLE_ON = "<green>Activado";
        public static final String TOGGLE_OFF = "<gray>Desactivado";
        public static final String TOGGLE_FLIP = "cambiarlo";
        public static final String CLICK_LEFT = "<color #A8E6CF>◀ Clic Izq. para {action}";
        public static final String CLICK_RIGHT = "<color #A0D2F0>▶ Clic Der. para {action}";
        public static final String INPUT_CURRENT = "<gray>Actual: <white>{value}</white>";
        public static final String INPUT_EDIT = "<yellow>Clic izquierdo para escribir en el chat";
        public static final String INPUT_CLEAR = "<yellow>Clic derecho para borrar";
        public static final String PROMPT = "<gray>Escribe en el chat el nuevo valor de <white>{field}</white> o escribe <white>cancelar</white> para volver.";

        private Gui() {
        }
    }

    /** Words that can be written in any text between double braces, such as {{PREFIX}}. */
    public static final class Variables {
        public static final String PREFIX = "<b><gradient:#920000:#BA5B5B:#920000><shadow:#3A0620:1>Enriquecraft</shadow></gradient></b>";
        public static final String SEPARATOR = "<dark_gray>»</dark_gray>";

        private Variables() {
        }
    }

    public static final class Enriquecraft {
        public static final String DESCRIPTION = "Comandos generales de Enriquecraft";

        private Enriquecraft() {
        }
    }

    public static final class Help {
        public static final String DESCRIPTION = "Muestra los comandos disponibles";
        public static final String HEADER = "<bold>Comandos disponibles</bold>";
        public static final String ENTRY = "<color #F2B134>/{command}</color> <gray>-</gray> {description}";
        public static final String USAGE_HEADER = "<bold>/{command}</bold> <gray>-</gray> {description}";
        public static final String USAGE_LINE = "<gray>-</gray> <color #F2B134>/{usage}</color>";
        public static final String UNKNOWN_COMMAND = "No existe un comando disponible llamado <bold>{command}</bold>.";

        private Help() {
        }
    }

    public static final class Info {
        public static final String DESCRIPTION = "Muestra información del mod y del servidor";
        public static final String BODY = """
                <bold>{name}</bold> <gray>v{version}</gray>
                <gray>Minecraft:</gray> {minecraft}
                <gray>Fabric Loader:</gray> {loader}
                <gray>Jugadores:</gray> {players}/{maxPlayers}""";

        private Info() {
        }
    }

    public static final class Reload {
        public static final String DESCRIPTION = "Recarga la configuración del mod";
        public static final String SUCCESS = "Configuración recargada.";
        public static final String WITH_ISSUES = "Configuración recargada con <bold>{count}</bold> aviso(s). Revisa la consola para ver el detalle.";
        public static final String INVALID_VALUE = "<gray>-</gray> <yellow>{path}</yellow>: valor no válido, se usa el valor por defecto.";
        public static final String UNKNOWN_KEY = "<gray>-</gray> <yellow>{path}</yellow>: clave desconocida, no tiene efecto.";
        public static final String SYNTAX_ERROR = "El archivo de configuración tiene errores de sintaxis y no se pudo leer. Se mantienen los valores anteriores. Revisa la consola para ver el detalle.";

        private Reload() {
        }
    }

    public static final class Ping {
        public static final String DESCRIPTION = "Muestra tu latencia con el servidor";
        public static final String RESULT = "Tu latencia es de <bold>{ping} ms</bold>.";

        private Ping() {
        }
    }

    public static final class Tps {
        public static final String DESCRIPTION = "Muestra los ticks por segundo del servidor";
        public static final String RESULT = "<gold>TPS de los últimos 1m, 5m, 15m: </gold>{one}<gold>, </gold>{five}<gold>, </gold>{fifteen}";

        private Tps() {
        }
    }

    public static final class StatTracker {
        public static final String DESCRIPTION = "Muestra a los jugadores con más horas jugadas, muertes u otra estadística";
        public static final String HEADER = "<gold>Top {amount} de {stat}</gold> <gray>(página {page} de {pages})</gray>";
        public static final String ROW = "<gray>{rank}.</gray> <white>{player}</white> <dark_gray>»</dark_gray> <green>{value}</green>";
        public static final String EMPTY = "<red>Nadie tiene aún la estadística <white>{stat}</white>.";
        public static final String UNKNOWN = "<red>No existe la estadística <white>{stat}</white>. Prueba con <white>deaths</white> o <white>play_time</white>.";
        public static final String BAD_PAGE = "<red>La página <white>{page}</white> no existe: solo hay {pages}.";
        public static final String PREVIOUS = "<yellow>« Anterior";
        public static final String NEXT = "<yellow>Siguiente »";
        public static final String GO_TO_PAGE = "<gray>Ver la página {page}";
        public static final String NOT_ALLOWED = "<red>No tienes permiso para usar este comando.";

        private StatTracker() {
        }
    }

    public static final class Broadcast {
        public static final String DESCRIPTION = "Envía un mensaje a todos los jugadores, con o sin prefijo";

        private Broadcast() {
        }
    }
}
