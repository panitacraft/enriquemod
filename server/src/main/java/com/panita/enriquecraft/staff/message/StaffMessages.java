package com.panita.enriquecraft.staff.message;

/**
 * Every player-visible text of the staff module, in Spanish, grouped by feature. The module owns
 * its texts; see {@code core.message.Messages} for the core module's.
 */
public final class StaffMessages {

    private StaffMessages() {
    }

    public static final class Staff {
        public static final String DESCRIPTION = "Herramientas para el equipo de administración; sin argumentos abre el menú";

        public static final String MENU_TITLE = "Menú del Staff";
        public static final String COORDINATES_NAME = "<gold>Coordenadas";
        public static final String COORDINATES_LORE = "<gray>Lugares guardados del servidor";
        public static final String ITEMS_NAME = "<light_purple>Objetos";
        public static final String ITEMS_LORE = "<gray>Objetos personalizados guardados";
        public static final String DEATHS_NAME = "<red>Muertes";
        public static final String DEATHS_LORE = "<gray>Inventarios de muerte de los jugadores";
        public static final String OPEN = "abrir";
        public static final String NO_ACCESS = "<gray>No tienes acceso a ninguna herramienta";

        private Staff() {
        }
    }

    public static final class Mode {
        public static final String DESCRIPTION = "Cambia entre jugador normal y modo staff: guarda tus cosas y tu posición y te pone en creativo, o te lo devuelve";
        public static final String ENTERED = "Modo staff <bold>activado</bold>: tu inventario está guardado y lo recuperas al volver a usar <white>/staff mode</white>.";
        public static final String LEFT = "Modo staff <bold>desactivado</bold>: has recuperado tu inventario, atributos y efectos, y has vuelto a donde estabas.";
        public static final String LEFT_HERE = "Modo staff <bold>desactivado</bold>: has recuperado tu inventario, atributos y efectos, pero la dimensión donde estabas ya no existe, así que te quedas aquí.";
        public static final String DEAD = "No puedes cambiar de modo mientras estás muerto.";
        public static final String STILL_ACTIVE = "Sigues en modo staff y tu inventario está guardado. Usa <white>/staff mode</white> para recuperarlo.";

        private Mode() {
        }
    }

    public static final class Coordinates {
        public static final String DESCRIPTION = "Gestiona las coordenadas guardadas; sin argumentos abre el menú";
        public static final String SAVE_DESCRIPTION = "Guarda tu posición actual con un nombre";
        public static final String REMOVE_DESCRIPTION = "Elimina una coordenada guardada";
        public static final String TP_DESCRIPTION = "Te teletransporta a una coordenada guardada";

        public static final String SAVED = "Coordenada <bold>{name}</bold> guardada en {dimension} (<white>{x}, {y}, {z}</white>).";
        public static final String DUPLICATE = "Ya existe una coordenada llamada <bold>{name}</bold>.";
        public static final String INVALID_NAME = "El nombre debe tener de 1 a 32 caracteres: letras, números, _ y -.";
        public static final String REMOVED = "Coordenada <bold>{name}</bold> eliminada.";
        public static final String NOT_FOUND = "No existe ninguna coordenada llamada <bold>{name}</bold>.";
        public static final String TELEPORTED = "Te has teletransportado a <bold>{name}</bold>.";
        public static final String DIMENSION_UNAVAILABLE = "La dimensión de <bold>{name}</bold> ({dimension}) no está disponible.";

        public static final String MENU_TITLE = "Coordenadas guardadas";
        public static final String ENTRY_NAME = "<gold>→ {name}";
        public static final String ENTRY_ID = "<gray>ID: <white>{id}";
        public static final String ENTRY_DIMENSION = "<gray>Dimensión: <white>{dimension}";
        public static final String ENTRY_POSITION = "<gray>Posición: <white>{position}";
        public static final String ENTRY_SAVED_BY = "<gray>Guardada por: <white>{player}";
        public static final String ENTRY_DATE = "<gray>Fecha: <white>{date}";

        public static final String DETAIL_TITLE = "Detalles de la coordenada";
        public static final String DETAIL_NAME = "<gold>{name}";
        public static final String DETAIL_NAME_HINT = "<yellow>Nombre visible";
        public static final String DETAIL_TELEPORT = "<green>Ir a esta coordenada";
        public static final String DETAIL_TELEPORT_LORE = "<gray>Te teletransporta hasta aquí";
        public static final String DETAIL_DELETE = "<red>Eliminar";
        public static final String DETAIL_DELETE_LORE = "<gray>Elimina esta coordenada";

        public static final String DELETE_TITLE = "Eliminar coordenada";
        public static final String DELETE_HEADLINE = "<red>¿Eliminar <gold>{name}</gold>?";
        public static final String DELETE_WARNING = "<gray>Esta acción no se puede deshacer.";

        public static final String ICON_MENU_TITLE = "Elegir icono";
        public static final String ICON_CURRENT = "<yellow>Icono actual";
        public static final String ICON_HEAD_NAME = "<gold>Cabeza de jugador";
        public static final String ICON_HEAD_LORE = "<gray>Usa la cabeza de un jugador como icono";
        public static final String ICON_HEAD_OWNER = "<gray>Actual: <white>{player}";
        public static final String ICON_MAPS_NAME = "<gold>Mapas de estructuras";
        public static final String ICON_MAPS_LORE = "<gray>Un mapa distinto para cada estructura";
        public static final String HEAD_TITLE = "Cabeza de jugador";
        public static final String HEAD_HINT = "<yellow>Nombre del jugador";
        public static final String HEAD_LABEL = "<gray>Nombre de Jugador";
        public static final String HEAD_PLACEHOLDER = "Escribir nombre";
        public static final String HEAD_HELP = "<gray>Escribe el nombre del jugador cuya cabeza será el icono.";
        public static final String HEAD_INVALID = "<red>Nombre no válido: de 3 a 16 letras, números o _.";
        public static final String HEAD_UNKNOWN = "<red>No se encontró a ningún jugador con ese nombre.";
        public static final String MAPS_TITLE = "Mapas de estructuras";

        public static final String FILTER_DIMENSION = "<gray>Dimensión: <white>{dimension}";
        public static final String FILTER_TODAY = "<gray>Fecha: <white>hoy";
        public static final String FILTER_WEEK = "<gray>Fecha: <white>últimos 7 días";
        public static final String FILTER_MONTH = "<gray>Fecha: <white>últimos 30 días";
        public static final String FILTER_USER = "<gray>Usuario: <white>{player}";

        private Coordinates() {
        }
    }

    public static final class Items {
        public static final String DESCRIPTION = "Gestiona los objetos personalizados guardados; sin argumentos abre el menú";
        public static final String SAVE_DESCRIPTION = "Guarda el objeto de tu mano como objeto personalizado";
        public static final String REMOVE_DESCRIPTION = "Elimina un objeto personalizado guardado";
        public static final String INFO_DESCRIPTION = "Muestra los datos de un objeto personalizado";

        public static final String EMPTY_HAND = "Sostén en la mano el objeto que quieres guardar.";
        public static final String SAVED = "Objeto <bold>{name}</bold> guardado ({item} x{count}).";
        public static final String DUPLICATE = "Ya existe un objeto llamado <bold>{name}</bold>.";
        public static final String INVALID_NAME = "El nombre debe tener de 1 a 32 caracteres: letras minúsculas, números y _.";
        public static final String REMOVED = "Objeto <bold>{name}</bold> eliminado.";
        public static final String NOT_FOUND = "No existe ningún objeto llamado <bold>{name}</bold>.";
        public static final String GIVEN = "Has recibido <bold>{name}</bold>.";
        public static final String BUILT_IN_REMOVE = "El objeto <bold>{name}</bold> viene con el mod y no se puede eliminar.";
        public static final String BUILT_IN_INFO = "<gray>Objeto incluido en el mod";

        public static final String INFO_HEADER = "<bold>{name}</bold>";
        public static final String INFO_ID = "<gray>ID: <white>{id}";
        public static final String INFO_ITEM = "<gray>Objeto: <white>{item} x{count}";
        public static final String INFO_SAVED_BY = "<gray>Guardado por: <white>{player}";
        public static final String INFO_DATE = "<gray>Fecha: <white>{date}";

        public static final String MENU_TITLE = "Objetos personalizados";
        public static final String ENTRY_ID = "<gray>ID: <white>{id}";
        public static final String ENTRY_ID_LINE = "<dark_gray>{id}";
        public static final String ENTRY_SAVED_BY = "<gray>Guardado por: <white>{player}";
        public static final String ENTRY_DATE = "<gray>Fecha: <white>{date}";

        public static final String DETAIL_TITLE = "Detalles del objeto";
        public static final String DETAIL_DELETE = "<red>Eliminar";
        public static final String DETAIL_DELETE_LORE = "<gray>Elimina este objeto guardado";
        public static final String DETAIL_SHOW = "<gray>▾ Mostrar detalles";
        public static final String DETAIL_HIDE = "<gray>▴ Ocultar detalles";

        public static final String DELETE_TITLE = "Eliminar objeto";
        public static final String DELETE_HEADLINE = "<red>¿Eliminar <gold>{name}</gold>?";
        public static final String DELETE_WARNING = "<gray>Esta acción no se puede deshacer.";

        // Count and durability read plainly; every other fact has its own color so the values stand out from their labels.
        public static final String META_LINE = "<gray>{label}: <white>{value}";
        public static final String META_LINE_DETAIL = "<gray>{label}: <color #A0D2F0>{value}";
        public static final String META_SECTION = "<gray>{label}:";
        public static final String META_ENCHANTMENT = "  <color #C9A7F2>{value}";
        public static final String META_ATTRIBUTE = "  <color #F5E1A4>{value}";
        public static final String META_NONE = "<gray>Sin datos adicionales";
        public static final String META_COUNT = "Cantidad";
        public static final String META_DURABILITY = "Durabilidad";
        public static final String META_ENCHANTMENTS = "Encantamientos";
        public static final String META_STORED_ENCHANTMENTS = "Encantamientos guardados";
        public static final String META_ATTRIBUTES = "Atributos";
        public static final String META_MODEL_DATA = "Datos de modelo";
        public static final String META_ITEM_MODEL = "Modelo";
        public static final String META_DYE = "Color";
        public static final String META_UNBREAKABLE = "Irrompible";
        public static final String META_YES = "Sí";
        public static final String META_REPAIR_COST = "Coste de reparación";
        public static final String META_RARITY = "Rareza";
        public static final String META_TOOLTIP_HIDDEN = "Tooltip oculto";
        public static final String META_HIDDEN_COMPONENTS = "Datos ocultos en el tooltip";
        public static final String META_OTHER = "Otros datos";

        private Items() {
        }
    }

    /** The wands of the staff: the items (name and lore) and what they report. */
    public static final class Wands {
        public static final String VOICE_NAME = "<gold>Varita de voz";
        public static final String VOICE_LORE = "<gray>Golpea a un jugador para silenciarlo en el chat de voz, o devolverle la voz si ya lo estaba.";
        public static final String GAME_MODE_NAME = "<yellow>Varita de aventura";
        public static final String GAME_MODE_LORE = "<gray>Golpea a un jugador para pasarlo de supervivencia a aventura, o de aventura a supervivencia.";
        public static final String PVP_NAME = "<light_purple>Varita de paz";
        public static final String PVP_LORE = "<gray>Golpea a un jugador para quitarle el PvP (no ataca ni recibe daño de otros jugadores), o devolvérselo.";
        public static final String RESET_NAME = "<white>Varita de restauración";
        public static final String RESET_LORE = "<gray>Golpea a cualquier jugador para quitar los efectos de todas las varitas: todos con voz, en supervivencia y con PvP.";
        public static final String TELEPORT_NAME = "<aqua>Varita de traslado";
        public static final String TELEPORT_LORE = "<gray>Golpea a un jugador para enviarlo al punto definido por el servidor.";
        public static final String STAFF_ONLY_LORE = "<dark_gray>Solo funciona en manos del staff.";

        public static final String TELEPORTED = "Has enviado a <bold>{player}</bold> a <white>{x}, {y}, {z}</white> en {dimension}.";
        public static final String DIMENSION_UNAVAILABLE = "La dimensión {dimension} no está disponible.";
        public static final String BOT_TARGET = "Las varitas solo funcionan con jugadores reales.";

        public static final String VOICE_MUTED = "<bold>{player}</bold> ha sido silenciado en el chat de voz.";
        public static final String VOICE_UNMUTED = "<bold>{player}</bold> ya puede hablar en el chat de voz.";
        public static final String VOICE_MUTED_FOR_PLAYER = "Un miembro del staff te ha silenciado en el chat de voz.";
        public static final String VOICE_UNMUTED_FOR_PLAYER = "Un miembro del staff te ha devuelto la voz en el chat de voz.";
        public static final String TELEPORTED_FOR_PLAYER = "Un miembro del staff te ha teletransportado.";

        public static final String MODE_SURVIVAL = "supervivencia";
        public static final String MODE_ADVENTURE = "aventura";
        public static final String MODE_CREATIVE = "creativo";
        public static final String MODE_SPECTATOR = "espectador";
        public static final String GAME_MODE_CHANGED = "<bold>{player}</bold> ahora está en modo {mode}.";
        public static final String GAME_MODE_CHANGED_FOR_PLAYER = "Un miembro del staff ha cambiado tu modo de juego a {mode}.";
        public static final String GAME_MODE_UNCHANGED = "<bold>{player}</bold> está en modo {mode}: la varita solo alterna entre supervivencia y aventura.";
        public static final String RESTORED_ON_RETURN = "Un miembro del staff ha restablecido tu modo de juego a supervivencia.";

        public static final String PVP_DISABLED = "<bold>{player}</bold> ya no puede atacar ni recibir daño de otros jugadores.";
        public static final String PVP_ENABLED = "<bold>{player}</bold> vuelve a participar en el PvP.";
        public static final String PVP_DISABLED_FOR_PLAYER = "Un miembro del staff ha desactivado tu PvP: no puedes atacar ni recibir daño de otros jugadores.";
        public static final String PVP_ENABLED_FOR_PLAYER = "Un miembro del staff ha reactivado tu PvP.";
        public static final String PVP_BLOCKED_ATTACKER = "<red>Tu PvP está desactivado: no puedes atacar a otros jugadores.";
        public static final String PVP_BLOCKED_VICTIM = "<red>{player} tiene el PvP desactivado.";

        public static final String RESET_DONE = "Efectos de las varitas quitados: <white>{muted}</white> con la voz devuelta, <white>{adventure}</white> en supervivencia y <white>{pvp}</white> con el PvP reactivado.";
        public static final String RESET_NOTHING = "No había ningún efecto de varita que quitar.";

        private Wands() {
        }
    }

    public static final class Deaths {
        public static final String DESCRIPTION = "Abre los inventarios de muerte de un jugador para inspeccionarlos y recuperarlos";
        public static final String SINGLE_PLAYER = "Indica un único jugador.";

        public static final String LIST_TITLE = "Muertes de {player}";
        public static final String ENTRY_NAME = "<red>☠ Muerte del {date}";
        public static final String ENTRY_CAUSE = "<gray>Causa: <white>{cause}";
        public static final String ENTRY_DIMENSION = "<gray>Dimensión: <white>{dimension}";
        public static final String ENTRY_POSITION = "<gray>Posición: <white>{position}";
        public static final String ENTRY_ITEMS = "<gray>Objetos: <white>{count}";
        public static final String ENTRY_DATE = "<gray>Fecha: <white>{date}";
        public static final String ENTRY_XP = "<gray>Nivel de experiencia: <white>{level}";
        public static final String ENTRY_RESTORED = "<green>✔ Inventario devuelto el {date}";

        public static final String PLAYERS_TITLE = "Muertes";
        public static final String PLAYER_DEATHS = "<gray>Muertes guardadas: <white>{count}";
        public static final String PLAYER_LAST = "<gray>Última: <white>{date}";
        public static final String PLAYER_NAME = "<gold>{player}";

        public static final String INSPECT_TITLE = "Inventario de {player}";
        public static final String BACK = "<yellow>Volver a la lista";
        public static final String TELEPORT_NAME = "<aqua>Ir al lugar de la muerte";
        public static final String TELEPORT_LORE = "<gray>Te teletransporta a las coordenadas exactas.";
        public static final String CHESTS_NAME = "<gold>Obtener en cofres";
        public static final String CHESTS_LORE = "<gray>Empaqueta todo el inventario en cofres y te los entrega.";
        public static final String RESTORE_NAME = "<green>Devolver al jugador";
        public static final String RESTORE_LORE = "<gray>Añade los objetos al inventario del jugador.";
        public static final String RESTORE_WARNING = "<red>El jugador debe estar conectado.";
        public static final String DELETE_NAME = "<dark_red>Eliminar registro";
        public static final String DELETE_LORE = "<gray>Borra este inventario de muerte para siempre.";
        public static final String DELETE_TITLE = "Eliminar muerte";
        public static final String DELETE_HEADLINE = "<red>¿Eliminar la <gold>muerte del {date}</gold>?";
        public static final String DELETE_WARNING = "<gray>Esta acción no se puede deshacer.";
        public static final String RESTORE_AGAIN = "<gold>Ya se devolvió: hacerlo otra vez duplica los objetos.";
        public static final String INFO_NAME = "<white>Datos de la muerte";

        public static final String CHEST_NAME = "<gold>Inventario de {player}";
        public static final String CHEST_NAME_PART = "<gold>Inventario de {player} ({number}/{total})";

        public static final String TELEPORTED = "Te has teletransportado al lugar de la muerte de <bold>{player}</bold>.";
        public static final String DIMENSION_UNAVAILABLE = "La dimensión {dimension} no está disponible.";
        public static final String ITEM_GIVEN = "Has recibido una copia de {item}.";
        public static final String CHESTS_GIVEN = "Has recibido <bold>{count}</bold> cofre(s) con el inventario de <bold>{player}</bold>.";
        public static final String RESTORED = "Se devolvieron <bold>{count}</bold> objeto(s) a <bold>{player}</bold>.";
        public static final String RESTORED_TO_PLAYER = "Un miembro del equipo te ha devuelto tus objetos perdidos.";
        public static final String TARGET_OFFLINE = "<bold>{player}</bold> debe estar conectado para recibir sus objetos.";
        public static final String DELETED = "Registro de muerte eliminado.";

        private Deaths() {
        }
    }

    public static final class Stats {
        public static final String DESCRIPTION = "Cambia una estadística de uno o varios jugadores, estén conectados o no";
        public static final String NOT_A_STATISTIC = "<bold>{criteria}</bold> no es una estadística.";
        public static final String CHANGED = "{stat} de <bold>{player}</bold>: {before} → <bold>{after}</bold>";
        public static final String NO_RECORD = "<bold>{player}</bold> no tiene estadísticas guardadas.";
        public static final String UNREADABLE = "No se pudo leer el archivo de estadísticas de <bold>{player}</bold>; no se ha cambiado.";
        public static final String NOT_SAVED = "No se pudieron guardar las estadísticas de <bold>{player}</bold>.";

        private Stats() {
        }
    }
}
