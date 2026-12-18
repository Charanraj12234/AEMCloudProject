package com.adobe.aem.guides.demo.core.models;
import com.day.cq.dam.api.Asset;
import com.day.cq.dam.api.DamConstants;
import com.day.cq.wcm.api.Page;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;

@Model(
    adaptables = SlingHttpServletRequest.class,
    adapters = MediaBreakerModel.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class MediaBreakerModel {

    // Update this path to match your exact Article Page template in /conf
    private static final String ARTICLE_TEMPLATE_PATH = "/conf/demo/settings/wcm/templates/article-page";

    @SlingObject
    private ResourceResolver resourceResolver;

    @ScriptVariable
    private Page currentPage;

    @ValueMapValue
    private String layout;

    @ValueMapValue
    private String singleMediaPath;

    @ValueMapValue
    private String caption;

    @ValueMapValue
    @Default(booleanValues = false)
    private boolean topDivider;

    @ValueMapValue
    @Default(booleanValues = false)
    private boolean bottomDivider;

    @ChildResource
    private List<Resource> mediaItems;

    private boolean articlePage;
    private boolean video;
    private String videoDuration;

    @PostConstruct
    protected void init() {
        // 1. Check if current page uses the Article Page template
        if (currentPage != null && currentPage.getTemplate() != null) {
            articlePage = StringUtils.equals(
                currentPage.getTemplate().getPath(),
                ARTICLE_TEMPLATE_PATH
            );
        }

        // 2. Inspect DAM asset for single media variations
        if (StringUtils.isNotBlank(singleMediaPath)) {
            Resource assetResource = resourceResolver.getResource(singleMediaPath);
            if (assetResource != null) {
                Asset asset = assetResource.adaptTo(Asset.class);
                if (asset != null) {
                    String mimeType = asset.getMimeType();
                    if (StringUtils.startsWithIgnoreCase(mimeType, "video/")) {
                        video = true;
                        String duration = asset.getMetadataValue("xmpDM:duration");
                        if (StringUtils.isBlank(duration)) {
                            duration = asset.getMetadataValue(DamConstants.DC_EXTENT);
                        }
                        videoDuration = formatDuration(duration);
                    }
                }
            }
        }
    }

    private String formatDuration(String rawDuration) {
        if (StringUtils.isBlank(rawDuration)) {
            return StringUtils.EMPTY;
        }
        try {
            double totalSeconds = Double.parseDouble(rawDuration);
            int minutes = (int) (totalSeconds / 60);
            int seconds = (int) (totalSeconds % 60);
            return String.format("%02d:%02d", minutes, seconds);
        } catch (NumberFormatException e) {
            return rawDuration;
        }
    }

    public String getLayout() {
        return layout;
    }

    public String getSingleMediaPath() {
        return singleMediaPath;
    }

    public String getCaption() {
        return caption;
    }

    public boolean isTopDivider() {
        return topDivider;
    }

    public boolean isBottomDivider() {
        return bottomDivider;
    }

    public List<Resource> getMediaItems() {
        return mediaItems != null ? mediaItems : Collections.emptyList();
    }

    public boolean isArticlePage() {
        return articlePage;
    }

    public boolean isVideo() {
        return video;
    }

    public String getVideoDuration() {
        return videoDuration;
    }
}