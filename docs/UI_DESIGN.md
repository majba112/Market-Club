# Night Bazaar UI System — Market Place

## Concept

The Marketplace app uses a **Night Bazaar** identity: the feeling of a small after-dark market where ordinary goods are placed in warm pools of light. It is a bespoke marketplace system, not a reused social-feed, bulletin-board, workshop, editorial-gallery, or postcard design.

## Palette

| Token | Value | Role |
|---|---:|---|
| Bazaar midnight | `#1D1730` | Top bars, storefront mastheads, dark night surfaces |
| Bazaar indigo | `#514483` | Outlines, navigation emphasis, secondary controls |
| Lantern amber | `#F2B84B` | Primary calls to action, price tags, warm highlights |
| Bazaar lilac | `#E9E3F5` | Category labels and gentle product panels |
| Mint sign | `#86C8B1` | Market-sign micro-labels |
| Warm paper | `#FFFBF2` | Main app background |
| Dark ink | `#2B2738` | Clear editorial text |

## Distinctive elements

- Deep night storefront hero with a mint “open after sunset” market sign
- Lantern-amber primary buttons instead of conventional app-blue calls to action
- Slightly layered stall cards with a low shadow rail, rather than plain flat cards
- Amber price tickets and lilac category labels
- Marketplace language: **Browse the bazaar**, **Set up a stall**, **Saved finds**, **My stall**, and **Tend listing**
- Warm paper canvas with purple/indigo ink, replacing bright white dashboard styling

## Screens updated

| Screen | Treatment |
|---|---|
| Sign in | Dark storefront welcome panel and warm amber entry action |
| Registration | Seller-focused “claim your little corner” onboarding |
| Browse | Night masthead, overlapping search field, and layered market cards |
| Saved finds | A keepsake-style saved-goods panel and search |
| Set up a stall | Framed photo display and market-sign publishing flow |
| My stall | Copper/amber-edged inline editor for seller-owned items |
| Navigation | Night Bazaar drawer header with seller profile details |
| Password | Private-corner account-security composition |

## Functionality preserved by the visual layer

The visual design is XML/resource-only. Application behavior remains Kotlin/Firebase driven:

- Email/password account lifecycle and session persistence
- Seller-name uniqueness transaction
- Listing creation, live feed, search, image compression, edit, and delete
- Favourites in a dedicated `favorites` Firestore collection
- ViewBinding, navigation destination, and Firestore security-rule coverage
