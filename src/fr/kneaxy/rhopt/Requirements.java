package fr.kneaxy.rhopt;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import rhskillable.rhskillable.client.core.Aptitudes;
import rhskillable.rhskillable.handler.HandlerAptitude;
import rhskillable.rhskillable.handler.HandlerConfigCommon;

/** Cache the table, never player state, item stacks, equipment or eligibility decisions. */
public final class Requirements {
    /** Becomes false when this version of RHSkillable has different classes. */
    public static volatile boolean supported=true;
    private static volatile Requirements active;
    private final List<?> source;
    private final int length;
    private final Map<String,List<Aptitudes>> byItem;

    private Requirements(List<?> source) {
        this.source=source;
        length=source.size();
        // Keep RHSkillable's own parsing, tag handling and repeated-key semantics.
        byItem=HandlerAptitude.getAptitude();
    }

    private boolean matches(List<?> list) {
        return source==list && length==list.size();
    }

    private static synchronized Requirements refresh() {
        for (int attempt=0;;attempt++) {
            List<?> list=HandlerConfigCommon.lockItemList.get();
            Requirements current=active;
            if(current!=null && current.matches(list)) return current;
            Requirements next=new Requirements(list);
            // Do not publish a result built across two Forge config generations.
            if (!next.matches(HandlerConfigCommon.lockItemList.get())) {
                if (attempt==0) continue;
                return next;
            } else {
                active=next;
                System.out.println("[RH-Optimizations] Rebuilt requirement index for "+next.length+" rules.");
                return next;
            }
        }
    }

    public static List<Aptitudes> get(String id) {
        Requirements snapshot=active;
        if(snapshot==null || !snapshot.matches(HandlerConfigCommon.lockItemList.get())) snapshot=refresh();
        List<Aptitudes> found=snapshot.byItem.get(id);
        // Caller-visible lists remain mutable and isolated. Aptitudes has no mutators.
        return found==null ? null : new ArrayList<>(found);
    }
}
