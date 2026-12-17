# Yüzsüz Misafir (`yuzsuz_misafir`) — GitHub Kurulum ve Tüm Mod Dosyaları

`.zip` dosyasını tablette aramana gerek kalmaması için tüm klasör yollarını ve dosya içeriklerini tek bir `.md` rehberinde topladım. GitHub'da ana klasörde (**`Ygevwvqgqf`**) **Add file → Create new file** diyerek aşağıdaki **dosya yolunu** üst kutuya yapıştırıp, **içeriğini** de kod kutusuna yapıştırarak her dosyayı tek tek kaydedebilirsin.

> **Önemli Bilgi:** Aşağıdaki Java sınıfları (`Constants`, `YuzsuzMisafirFabric`, `YuzsuzMisafirNeoForge`) `slf4j`, Fabric ve NeoForge kütüphanelerini kullanır. Şu anki `build.gradle` içinde bu mod yükleyici eklentileri ve alt modül `build.gradle` dosyaları henüz eklenmediği için dosyaları yükledikten sonra GitHub Actions derlemesinde bağımlılık hatası alman normaldir. Dosyaları yükledikten sonra **Actions** sekmesindeki sonucu paylaşırsan veya istersen doğrudan Fabric/NeoForge `build.gradle` ayarlarını birlikte ekleriz.

---

## Mevcut Durum (Repoya Zaten Eklenenler)

- `.github/workflows/build.yml` — Eklendi
- `build.gradle` — Eklendi
- `settings.gradle` — Eklendi
- `gradle.properties` — Eklendi

---

## 1. Common (Ortak) Java Sınıfları

### Dosya 1
**Yol:** `common/src/main/java/com/yuzsuzmisafir/Constants.java`

```java
package com.yuzsuzmisafir;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {
    public static final String MOD_ID = "yuzsuz_misafir";
    public static final String MOD_NAME = "The Faceless Guest";
    public static final int REQUIRED_CLUES = 6;
    public static final int VILLAGE_STREETS = 20;
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);
}
```

### Dosya 2
**Yol:** `common/src/main/java/com/yuzsuzmisafir/HauntingManager.java`

```java
package com.yuzsuzmisafir;

public class HauntingManager {
    private int collectedClues = 0;
    private boolean ritualCompleted = false;

    public void addClue() {
        if (!ritualCompleted && collectedClues < Constants.REQUIRED_CLUES) {
            collectedClues++;
            Constants.LOG.info("Collected clue {}/{}", collectedClues, Constants.REQUIRED_CLUES);
        }
    }

    public int getCollectedClues() {
        return collectedClues;
    }

    public boolean canPerformRitual() {
        return !ritualCompleted && collectedClues >= Constants.REQUIRED_CLUES;
    }

    public void completeRitual() {
        ritualCompleted = true;
        Constants.LOG.info("Ritual completed! The village is at peace.");
    }

    public boolean isRitualCompleted() {
        return ritualCompleted;
    }
}
```

### Dosya 3
**Yol:** `common/src/main/java/com/yuzsuzmisafir/block/RitualAltarBlock.java`

```java
package com.yuzsuzmisafir.block;

import com.yuzsuzmisafir.HauntingManager;

public class RitualAltarBlock {
    public boolean tryActivate(HauntingManager manager) {
        if (manager.canPerformRitual()) {
            manager.completeRitual();
            return true;
        }
        return false;
    }
}
```

### Dosya 4
**Yol:** `common/src/main/java/com/yuzsuzmisafir/item/ClueNoteItem.java`

```java
package com.yuzsuzmisafir.item;

public class ClueNoteItem {
    private final int index;
    private final String title;
    private final String text;

    public ClueNoteItem(int index, String title, String text) {
        this.index = index;
        this.title = title;
        this.text = text;
    }

    public int getIndex() {
        return index;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }
}
```

### Dosya 5
**Yol:** `common/src/main/java/com/yuzsuzmisafir/entity/FacelessGuestEntity.java`

```java
package com.yuzsuzmisafir.entity;

public class FacelessGuestEntity {
    private boolean visible = false;

    public void updateVisibility(boolean isNight, boolean villagePurified) {
        this.visible = isNight && !villagePurified;
    }

    public boolean isVisible() {
        return visible;
    }
}
```

### Dosya 6
**Yol:** `common/src/main/java/com/yuzsuzmisafir/entity/GhostBicycleEntity.java`

```java
package com.yuzsuzmisafir.entity;

public class GhostBicycleEntity {
    private boolean spinning = false;

    public void setSpinning(boolean spinning) {
        this.spinning = spinning;
    }

    public boolean isSpinning() {
        return spinning;
    }
}
```

### Dosya 7
**Yol:** `common/src/main/java/com/yuzsuzmisafir/world/AbandonedVillageStructure.java`

```java
package com.yuzsuzmisafir.world;

import com.yuzsuzmisafir.Constants;

public class AbandonedVillageStructure {
    public int getStreetCount() {
        return Constants.VILLAGE_STREETS;
    }

    public String getSpecialStructuresSummary() {
        return "20 streets, Imam's House, Central Ritual Square, Shepherd Fires";
    }
}
```

---

## 2. Dil Dosyaları (Türkçe & İngilizce)

### Dosya 8
**Yol:** `common/src/main/resources/assets/yuzsuz_misafir/lang/tr_tr.json`

```json
{
  "block.yuzsuz_misafir.ritual_altar": "Ritüel Sunağı",
  "item.yuzsuz_misafir.clue_note": "Yırtık İpucu Notu",
  "entity.yuzsuz_misafir.faceless_guest": "Yüzsüz Misafir",
  "entity.yuzsuz_misafir.ghost_bicycle": "Hayalet Bisiklet"
}
```

### Dosya 9
**Yol:** `common/src/main/resources/assets/yuzsuz_misafir/lang/en_us.json`

```json
{
  "block.yuzsuz_misafir.ritual_altar": "Ritual Altar",
  "item.yuzsuz_misafir.clue_note": "Torn Clue Note",
  "entity.yuzsuz_misafir.faceless_guest": "Faceless Guest",
  "entity.yuzsuz_misafir.ghost_bicycle": "Ghost Bicycle"
}
```

---

## 3. Fabric Dosyaları

### Dosya 10
**Yol:** `fabric/src/main/java/com/yuzsuzmisafir/fabric/YuzsuzMisafirFabric.java`

```java
package com.yuzsuzmisafir.fabric;

import com.yuzsuzmisafir.Constants;
import net.fabricmc.api.ModInitializer;

public class YuzsuzMisafirFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Constants.LOG.info("Initialized {} on Fabric", Constants.MOD_NAME);
    }
}
```

### Dosya 11
**Yol:** `fabric/src/main/resources/fabric.mod.json`

```json
{
  "schemaVersion": 1,
  "id": "yuzsuz_misafir",
  "version": "${version}",
  "name": "The Faceless Guest",
  "description": "Abandoned 20-street village horror mod inspired by Turkish urban legends.",
  "environment": "*",
  "entrypoints": {
    "main": [
      "com.yuzsuzmisafir.fabric.YuzsuzMisafirFabric"
    ]
  },
  "depends": {
    "fabricloader": ">=0.16.0",
    "minecraft": ">=1.20.5",
    "java": ">=21"
  }
}
```

---

## 4. NeoForge Dosyaları

### Dosya 12
**Yol:** `neoforge/src/main/java/com/yuzsuzmisafir/neoforge/YuzsuzMisafirNeoForge.java`

```java
package com.yuzsuzmisafir.neoforge;

import com.yuzsuzmisafir.Constants;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class YuzsuzMisafirNeoForge {
    public YuzsuzMisafirNeoForge() {
        Constants.LOG.info("Initialized {} on NeoForge", Constants.MOD_NAME);
    }
}
```

### Dosya 13
**Yol:** `neoforge/src/main/resources/META-INF/neoforge.mods.toml`

```toml
modLoader="javafml"
loaderVersion="[2,)"
license="All Rights Reserved"

[[mods]]
modId="yuzsuz_misafir"
version="${file.jarVersion}"
displayName="The Faceless Guest"
description="Abandoned 20-street village horror mod inspired by Turkish urban legends."
```

---

## 5. Proje README Dosyası (İsteğe Bağlı)

### Dosya 14
**Yol:** `README.md`

```markdown
# The Faceless Guest (`yuzsuz_misafir`)

Java 21 Multi-loader (`common`, `fabric`, `neoforge`) starter template for the abandoned 20-street village horror mod.

## Included Starter Classes
- `Constants`: Mod ID, required clues (6), and 20-street village count.
- `HauntingManager`: Tracks collected clues and ritual completion state.
- `RitualAltarBlock`: Handles central square ritual activation once clues are gathered.
- `ClueNoteItem`: Represents story clues found across the village and Imam's House.
- `FacelessGuestEntity` & `GhostBicycleEntity`: Starter state holders for night entities and spinning bicycle events.
- `AbandonedVillageStructure`: Starter layout reference for the 20 streets, Imam's House, and ritual square.
```

---

## GitHub'a Nasıl Eklenir? (Tablet İçin Hızlı Yol)

1. **`Ygevwvqgqf`** reposunun ana klasörüne gel.
2. **Add file → Create new file** seçeneğine dokun.
3. Dosya adı kutusuna yukarıdaki **Yol** satırını tam olduğu gibi yapıştır (ör. `common/src/main/java/com/yuzsuzmisafir/Constants.java`). GitHub `/` işaretlerini gördüğünde klasörleri kendisi otomatik oluşturur.
4. İçerik alanına o dosyanın kodunu yapıştır ve **Commit changes** ile kaydet.
5. Dosyaları bitirdikten sonra **Actions** sekmesini kontrol et; derleme ayarlarını (`fabric` / `neoforge` eklentileri) birlikte tamamlamak için sonucu yazabilir veya ekran kaydı atabilirsin.
