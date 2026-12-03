package com.adobe.aem.guides.demo.core.listeners;

import java.util.HashMap;
import java.util.Map;

import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.dam.api.DamEvent;

@Component(
    service = EventHandler.class,
    immediate = true,
    property = {
        EventConstants.EVENT_TOPIC + "=" + DamEvent.EVENT_TOPIC
    }
)
@Designate(ocd = DamAssetEventHandler.Config.class)
public class DamAssetEventHandler implements EventHandler {

    private static final Logger LOG =
            LoggerFactory.getLogger(DamAssetEventHandler.class);

    @Reference
    private JobManager jobManager;

    private String damPath;

    @ObjectClassDefinition(name = "DAM Asset Change Listener")
    public @interface Config {

        @AttributeDefinition(name = "DAM Path")
        String damPath() default "/content/dam";
    }

    @Activate
    protected void activate(Config config) {
        damPath = config.damPath();

        LOG.info("DAM Event Handler activated for path: {}", damPath);
    }

    @Override
    public void handleEvent(Event event) {

        DamEvent damEvent = DamEvent.fromEvent(event);

        if (damEvent == null) {
            return;
        }

        String assetPath = damEvent.getAssetPath();

        if (assetPath == null ||
            !(assetPath.equals(damPath) ||
              assetPath.startsWith(damPath + "/"))) {
            return;
        }

        DamEvent.Type type = damEvent.getType();

        if (type != DamEvent.Type.ORIGINAL_UPDATED &&
            type != DamEvent.Type.METADATA_UPDATED &&
            type != DamEvent.Type.DAM_UPDATE_ASSET_WORKFLOW_COMPLETED) {
            return;
        }

        Map<String, Object> properties = new HashMap<>();
        properties.put("assetPath", assetPath);

        jobManager.addJob("demo/dam/asset/publish", properties);

        LOG.info("Publishing job created for asset: {}", assetPath);
    }
}
