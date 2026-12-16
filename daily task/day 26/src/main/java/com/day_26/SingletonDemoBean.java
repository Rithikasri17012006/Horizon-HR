
package com.horizonhr.day26;

import org.springframework.stereotype.Component;

@Component
public class SingletonDemoBean {

    public SingletonDemoBean() {
        System.out.println("[LIFECYCLE] Singleton bean created");
    }
}
