package com.ecs.display.eng;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

import com.ecs.display.common.MotionReadout;
import com.ecs.display.model.Engagement;
import com.ecs.display.model.WeaponConfig;
import com.ecs.display.plot.GraphicsView;
import com.ecs.display.service.EngagementService;
import com.ecs.display.service.WeaponConfigLists;
import com.ecs.display.service.WeaponConfigService;

/**
 * The Eng child. Forms on the right, the PPI on the left.
 * The parent shows this view or the wire-guidance view. This view does not swap pages.
 */
public class EngagementView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color DARK = new Color(28, 28, 30);
    private static final int FORM_WIDTH = 450;

    private final CardLayout formCards = new CardLayout();
    private final JPanel formSlot = new JPanel(formCards);
    private final JPanel rightColumn = new JPanel(new BorderLayout(0, 4));
    private final MotionReadout readout = new MotionReadout();
    private final GraphicsView plot = new GraphicsView();

    private EngagementParametersPanel parameters;
    private CreateWeaponConfigPanel weaponForm;
    private ModifyWeaponConfigPanel modifyWeaponForm;
    private DeleteWeaponConfigPanel deleteWeaponForm;
    private ListWeaponConfigPanel listWeaponForm;
    private ListEngagementPanel listEngagementForm;
    private EngagementService backend;
    private WeaponConfigService weaponBackend;
    /** ENGM id last chosen on the parameters form or the list form. Null when none. */
    private Integer selectedEngmId;
    private List modifyChoices = new LinkedList();
    private List listChoices = new LinkedList();
    private List deleteChoices = new LinkedList();

    public EngagementView() {
        super(new BorderLayout(4, 0));
        setBackground(DARK);
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        LookAndFeel previous = UIManager.getLookAndFeel();
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ex) {
            /* Keep the look that is already installed. */
        }
        parameters = new EngagementParametersPanel();
        weaponForm = new CreateWeaponConfigPanel();
        modifyWeaponForm = new ModifyWeaponConfigPanel();
        deleteWeaponForm = new DeleteWeaponConfigPanel();
        listWeaponForm = new ListWeaponConfigPanel();
        listEngagementForm = new ListEngagementPanel();
        try {
            UIManager.setLookAndFeel(previous);
        } catch (Exception ex) {
            /* Leave the look the forms were built with. */
        }
        backend = new EngagementService();
        weaponBackend = WeaponConfigService.modelCollection;
        wireForms();

        formSlot.setBackground(DARK);
        formSlot.setPreferredSize(new Dimension(FORM_WIDTH, 400));
        formSlot.add(parameters, "parameters");
        formSlot.add(weaponForm, "wconfig");
        formSlot.add(modifyWeaponForm, "modifyWeapon");
        formSlot.add(deleteWeaponForm, "deleteWeapon");
        formSlot.add(listWeaponForm, "listWeapon");
        formSlot.add(listEngagementForm, "listEngagement");
        formCards.show(formSlot, "parameters");

        rightColumn.setOpaque(false);
        rightColumn.setPreferredSize(new Dimension(FORM_WIDTH, 100));
        rightColumn.add(readout, BorderLayout.NORTH);
        rightColumn.add(formSlot, BorderLayout.CENTER);

        add(plot, BorderLayout.CENTER);
        add(rightColumn, BorderLayout.EAST);
    }

    /** The PPI this view paints. The simulator writes it until the server does. */
    public GraphicsView getPlot() {
        return plot;
    }

    /**
     * The ENGM id selected on this view, or null when the drop-down is blank.
     * The plot writer reads this when it builds the engagement snapshot.
     */
    public Integer getSelectedEngmId() {
        return selectedEngmId;
    }

    /**
     * Seed the parameters form for a demo: ENGM ids, engagement boxes, and weapon boxes.
     * Leaves the parameters card showing.
     */
    public void loadDemoParameters(String[] engmIds, Engagement engagement, WeaponConfig weapon) {
        parameters.setEngmIds(engmIds);
        if (engagement != null) {
            parameters.apply(engagement);
        }
        if (weapon != null) {
            parameters.applyWeapon(weapon);
        }
        selectedEngmId = parameters.getEngmId();
        showParameters();
    }

    /** Take the PPI off this view so wire guidance can show it. */
    public GraphicsView detachPlot() {
        remove(plot);
        revalidate();
        return plot;
    }

    /** Put the PPI back in the space beside the forms. */
    public void attachPlot(GraphicsView next) {
        if (next == null) {
            return;
        }
        add(next, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /** Kept so key and form listeners still compile. The PPI has no status strip. */
    public void setStatus(String text) {
    }

    /**
     * The shared COG / SOG / DSM strip. Same instance Eng and WC pass around.
     * Use this to load values; do not build a second readout.
     */
    public MotionReadout getReadout() {
        return readout;
    }

    /** Take COG/SOG/DSM off this view so the parent can place it on wire guidance. */
    public MotionReadout detachReadout() {
        rightColumn.remove(readout);
        rightColumn.revalidate();
        return readout;
    }

    /** Put COG/SOG/DSM back above the forms. */
    public void attachReadout(MotionReadout strip) {
        if (strip == null) {
            return;
        }
        rightColumn.add(strip, BorderLayout.NORTH);
        rightColumn.revalidate();
        rightColumn.repaint();
    }

    /** F1 through F12 while Eng is showing. */
    public void onKey(String key) {
        if ("F1".equals(key)) {
            onF1();
        } else if ("F2".equals(key)) {
            onF2();
        } else if ("F3".equals(key)) {
            onF3();
        } else if ("F4".equals(key)) {
            onF4();
        } else if ("F5".equals(key)) {
            onF5();
        } else if ("F6".equals(key)) {
            setStatus("F6");
        } else if ("F7".equals(key)) {
            setStatus("F7");
        } else if ("F8".equals(key)) {
            setStatus("F8");
        } else if ("F9".equals(key)) {
            setStatus("F9");
        } else if ("F10".equals(key)) {
            setStatus("F10");
        } else if ("F11".equals(key)) {
            setStatus("F11");
        } else if ("F12".equals(key)) {
            setStatus("F12");
        }
    }

    /** OK, Cancel, radios, and the name lists. */
    private void wireForms() {
        weaponForm.getOkButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                if (!weaponForm.withinLimits()) {
                    return;
                }
                WeaponConfig config = weaponForm.readForm();
                weaponBackend.create(config);
                parameters.applyWeapon(config);
                setStatus("Saved weapon configuration");
                showParameters();
            }
        });
        modifyWeaponForm.addWeaponListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                loadModifyChoices();
            }
        });
        modifyWeaponForm.addNameListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                if (modifyWeaponForm.isFilling()) {
                    return;
                }
                WeaponConfig selected = WeaponConfigLists.named(modifyChoices, modifyWeaponForm.getSelectedName());
                if (selected != null) {
                    modifyWeaponForm.apply(selected);
                }
            }
        });
        modifyWeaponForm.getOkButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                if (!modifyWeaponForm.withinLimits()) {
                    return;
                }
                WeaponConfig config = modifyWeaponForm.readForm();
                weaponBackend.update(config);
                parameters.applyWeapon(config);
                setStatus("Modified weapon configuration");
                showParameters();
            }
        });
        modifyWeaponForm.getCancelButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                setStatus("Cancel");
                showParameters();
            }
        });
        weaponForm.getCancelButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                setStatus("Cancel");
                showParameters();
            }
        });
        deleteWeaponForm.addWeaponListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                loadDeleteChoices();
            }
        });
        deleteWeaponForm.getOkButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                String name = deleteWeaponForm.getConfigName();
                weaponBackend.deleteMatch(deleteWeaponForm.getWeaponState(), name);
                setStatus("Delete " + name);
                showParameters();
            }
        });
        deleteWeaponForm.getCancelButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                setStatus("Cancel");
                showParameters();
            }
        });
        listWeaponForm.addWeaponListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                loadListChoices();
            }
        });
        listWeaponForm.addNameListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                if (listWeaponForm.isFilling()) {
                    return;
                }
                WeaponConfig selected = WeaponConfigLists.named(listChoices, listWeaponForm.getSelectedName());
                if (selected != null) {
                    listWeaponForm.apply(selected);
                }
            }
        });
        listWeaponForm.getCancelButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                setStatus("Cancel");
                showParameters();
            }
        });
        parameters.addEngmListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                if (parameters.isFilling()) {
                    return;
                }
                selectedEngmId = parameters.getEngmId();
            }
        });
        listEngagementForm.addEngmListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                if (listEngagementForm.isFilling()) {
                    return;
                }
                Integer engmId = listEngagementForm.getEngmId();
                selectedEngmId = engmId;
                Engagement selected = engmId == null ? null : backend.findByName(engmId.toString());
                if (selected != null) {
                    listEngagementForm.apply(selected);
                }
            }
        });
        listEngagementForm.getCancelButton().addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                setStatus("Cancel");
                showParameters();
            }
        });
    }

    /** F1. Create Weapon Configuration. */
    private void onF1() {
        weaponForm.reset();
        formCards.show(formSlot, "wconfig");
        setStatus("Create weapon configuration");
    }

    /** F2. Modify. The config list stays empty until a weapon type is chosen. */
    private void onF2() {
        modifyChoices = new LinkedList();
        modifyWeaponForm.reset();
        modifyWeaponForm.setNames(new String[0]);
        formCards.show(formSlot, "modifyWeapon");
        setStatus("Modify weapon configuration");
    }

    /** F3. Delete. The config list stays empty until a weapon type is chosen. */
    private void onF3() {
        deleteChoices = new LinkedList();
        deleteWeaponForm.reset();
        formCards.show(formSlot, "deleteWeapon");
        setStatus("Delete weapon config");
    }

    /** F4. List. The config list stays empty until a weapon type is chosen. */
    private void onF4() {
        listChoices = new LinkedList();
        listWeaponForm.reset();
        listWeaponForm.setNames(new String[0]);
        formCards.show(formSlot, "listWeapon");
        setStatus("List weapon configuration");
    }

    /** F5. List of engagements. Same form as Engagement Parameters, for display. */
    private void onF5() {
        // Their engagement ids are ints. The form and the plot keep that same number as text.
        List theirIds = theirEngagementIds();
        String[] names = engIdsAsText(theirIds);
        listEngagementForm.setEngmIds(names);
        selectedEngmId = listEngagementForm.getEngmId();
        if (names.length > 0) {
            Integer engmId = listEngagementForm.getEngmId();
            Engagement selected = engmId == null ? null : backend.findByName(engmId.toString());
            if (selected != null) {
                listEngagementForm.apply(selected);
            }
            setStatus("List engagement");
        } else {
            setStatus("No engagements");
        }
        formCards.show(formSlot, "listEngagement");
    }

    /** The page that is showing when the window opens, and after OK or Cancel. */
    private void showParameters() {
        formCards.show(formSlot, "parameters");
    }

    /** EHWT WAR or EHWT EXE on Modify. Asks the backend before OK. */
    private void loadModifyChoices() {
        if (modifyWeaponForm.isFilling()) {
            return;
        }
        modifyChoices = WeaponConfigLists.filter(everyWeaponConfig(), modifyWeaponForm.getWeaponState());
        showChoiceNames(modifyWeaponForm, modifyChoices);
    }

    /** EHWT WAR or EHWT EXE on List. Asks the backend before any other click. */
    private void loadListChoices() {
        if (listWeaponForm.isFilling()) {
            return;
        }
        listChoices = WeaponConfigLists.filter(everyWeaponConfig(), listWeaponForm.getWeaponState());
        showChoiceNames(listWeaponForm, listChoices);
    }

    /** EHWT WAR or EHWT EXE on Delete. Asks the backend before OK. */
    private void loadDeleteChoices() {
        if (deleteWeaponForm.isFilling()) {
            return;
        }
        deleteChoices = WeaponConfigLists.filter(everyWeaponConfig(), deleteWeaponForm.getWeaponState());
        deleteWeaponForm.setNames(WeaponConfigLists.names(deleteChoices));
    }

    /**
     * Every weapon-config model from their collection.
     * Their loop is {@code for (Model wc : collection.getAllWc())}.
     * Each model is copied into the list the form filters. The map stays where it is.
     */
    private List everyWeaponConfig() {
        return WeaponConfigLists.takenFrom(weaponBackend.getAllWc());
    }

    /**
     * Their engagement ids. Each entry is an {@link Integer}.
     * This sample builds that list from the stored names.
     * When their collection is wired, return their integer list from here and delete the loop.
     */
    private List theirEngagementIds() {
        String[] stored = backend.names();
        List ids = new LinkedList();
        if (stored == null) {
            return ids;
        }
        for (int i = 0; i < stored.length; i++) {
            Integer id = wholeEngagementId(stored[i]);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }

    /**
     * Their int ids as the text this form stores.
     * A null entry is skipped. {@code 12} becomes {@code "12"}.
     */
    private static String[] engIdsAsText(List ids) {
        if (ids == null || ids.size() == 0) {
            return new String[0];
        }
        String[] text = new String[ids.size()];
        int count = 0;
        for (int i = 0; i < ids.size(); i++) {
            Object item = ids.get(i);
            if (item instanceof Integer) {
                text[count] = ((Integer) item).toString();
                count++;
            }
        }
        if (count == text.length) {
            return text;
        }
        String[] trimmed = new String[count];
        for (int i = 0; i < count; i++) {
            trimmed[i] = text[i];
        }
        return trimmed;
    }

    /** The text when it is a whole number, otherwise null. */
    private static Integer wholeEngagementId(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.length() == 0) {
            return null;
        }
        try {
            return new Integer(Integer.parseInt(trimmed));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** Names from the filtered list go in the drop-down. The first configuration fills the fields. */
    private void showChoiceNames(CreateWeaponConfigPanel form, List found) {
        form.setNames(WeaponConfigLists.names(found));
        WeaponConfig first = WeaponConfigLists.first(found);
        if (first == null) {
            form.clearDetails();
            return;
        }
        form.apply(first);
    }
}
