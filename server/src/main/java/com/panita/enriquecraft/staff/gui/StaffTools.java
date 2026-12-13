package com.panita.enriquecraft.staff.gui;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The tools that modules loaded after the staff module added to the staff menu, in the order they were added, after the staff's own.
 */
public final class StaffTools {

    private final List<StaffTool> tools = new CopyOnWriteArrayList<>();

    public void register(StaffTool tool) {
        tools.add(tool);
    }

    public List<StaffTool> all() {
        return tools;
    }
}
