package com.adobe.aem.guides.demo.core.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.cq.dam.cfm.ContentElement;
import com.adobe.cq.dam.cfm.ContentFragment;

@Model(
    adaptables = Resource.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class DailyUpdatesModel {

    private static final Logger LOG =
            LoggerFactory.getLogger(DailyUpdatesModel.class);

    private static final int WITH_PROMO_CARDS = 3;
    private static final int WITHOUT_PROMO_CARDS = 4;

    @SlingObject
    private ResourceResolver resourceResolver;

    @ValueMapValue
    private String heading;

    @ValueMapValue
    private String description;

    @ValueMapValue
    private String layoutVariation;

    @ValueMapValue
    private String fragmentFolderPath;

    // Promo tab properties

    @ValueMapValue
    private String promoTitle;

    @ValueMapValue
    private String promoDescription;

    @ValueMapValue
    private String promoImage;

    // Content Fragment cards

    private List<DailyUpdateCard> cards = new ArrayList<>();

    @PostConstruct
    protected void init() {

        if (resourceResolver == null) {
            LOG.error("ResourceResolver is not available.");
            return;
        }

        if (fragmentFolderPath == null || fragmentFolderPath.trim().isEmpty()) {
            LOG.warn("Content Fragment folder path is not configured.");
            return;
        }

        Resource folder = resourceResolver.getResource(fragmentFolderPath);

        if (folder == null) {
            LOG.warn(
                    "Content Fragment folder does not exist: {}",
                    fragmentFolderPath
            );
            return;
        }

        readContentFragments(folder);

        LOG.info(
                "Daily Updates: Retrieved {} Content Fragments from {}",
                cards.size(),
                fragmentFolderPath
        );
    }

    private void readContentFragments(Resource folder) {

        ContentFragment contentFragment =
                folder.adaptTo(ContentFragment.class);

        if (contentFragment != null) {
            addCard(contentFragment);
            return;
        }

        for (Resource child : folder.getChildren()) {
            readContentFragments(child);
        }
    }

    private void addCard(ContentFragment fragment) {

        String title = getElementContent(fragment, "title");
        String cardDescription = getElementContent(fragment, "description");
        String image = getElementContent(fragment, "image");
        String category = getElementContent(fragment, "category");
        String publishDate = getElementContent(fragment, "publishDate");
        String cardLink = getElementContent(fragment, "cardLink");

        DailyUpdateCard card = new DailyUpdateCard(
                title,
                cardDescription,
                image,
                category,
                publishDate,
                cardLink
        );

        cards.add(card);
    }

    private String getElementContent(
            ContentFragment fragment,
            String elementName) {

        if (!fragment.hasElement(elementName)) {

            LOG.warn(
                    "Content Fragment element '{}' is missing in '{}'.",
                    elementName,
                    fragment.getName()
            );

            return "";
        }

        ContentElement element = fragment.getElement(elementName);

        if (element == null || element.getContent() == null) {
            return "";
        }

        return element.getContent();
    }

    // General tab getters

    public String getHeading() {
        return heading;
    }

    public String getDescription() {
        return description;
    }

    public String getLayoutVariation() {
        return layoutVariation;
    }

    public String getFragmentFolderPath() {
        return fragmentFolderPath;
    }

    // Promo tab getters

    public String getPromoTitle() {
        return promoTitle;
    }

    public String getPromoDescription() {
        return promoDescription;
    }

    public String getPromoImage() {
        return promoImage;
    }

    // Card getters

    public List<DailyUpdateCard> getCards() {
        return Collections.unmodifiableList(cards);
    }

    /**
     * With Promo Layout:
     *     Promo + 3 CF cards
     *
     * Without Promo Layout:
     *     4 CF cards
     */
    public List<DailyUpdateCard> getInitialCards() {

        int count = isPromoLayout()
                ? WITH_PROMO_CARDS
                : WITHOUT_PROMO_CARDS;

        int endIndex = Math.min(count, cards.size());

        return Collections.unmodifiableList(
                cards.subList(0, endIndex)
        );
    }

    /**
     * Remaining cards shown after clicking Show More.
     */
    public List<DailyUpdateCard> getRemainingCards() {

        int count = isPromoLayout()
                ? WITH_PROMO_CARDS
                : WITHOUT_PROMO_CARDS;

        int startIndex = Math.min(count, cards.size());

        return Collections.unmodifiableList(
                cards.subList(startIndex, cards.size())
        );
    }

    public boolean isHasMoreCards() {
        return !getRemainingCards().isEmpty();
    }

    public boolean isPromoLayout() {
        return "promo".equalsIgnoreCase(layoutVariation);
    }
}