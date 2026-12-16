
package com.horizonhr.day26;


import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PrototypeDemoBean {

    public PrototypeDemoBean() {
        System.out.println("[LIFECYCLE] Prototype bean created");
    }
}
