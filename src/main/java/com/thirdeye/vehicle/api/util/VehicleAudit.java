package com.thirdeye.vehicle.api.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.beanutils.BeanMap;
import org.apache.commons.beanutils.PropertyUtils;
import org.springframework.util.ObjectUtils;
import com.thirdeye.api.common.controller.UserHelper;
import com.thirdeye.vehicle.api.entity.Division;
import com.thirdeye.vehicle.api.entity.Vehicle;
import com.thirdeye.vehicle.api.repository.DivisionRepository;

public class VehicleAudit {
  private static final Set<String> STOP_WORDS = Stream.of("of").collect(Collectors.toSet());
  private static final Set<String> EXCLUDE_FIELDS =
      Stream.of("class", "vehicleDrivers", "currentLiveStatus", "engineInfo", "vehicleDriverName",
          "vehicleDriverId", "groundType").collect(Collectors.toSet());
  private static final Map<String, String> ALT_DISPLAY_NAMES = getAltDisplayNames();
  private static final Pattern WORD_FINDER = Pattern.compile("(([A-Z]?[a-z]+)|([A-Z])|([0-9]+))");
  private static final String NEWLINE = "\r\n";
  private List<String> modifiedFields = new ArrayList<>();
  private DivisionRepository divisionRepo;

  public VehicleAudit(DivisionRepository divisionRepo) {
    this.divisionRepo = divisionRepo;
  }

  public String getAuditString() {
    StringBuilder text = new StringBuilder();
    text.append("Existing Vehicle Record Updated in Eye-Site").append(NEWLINE).append(NEWLINE);
    text.append("Username: ").append(UserHelper.getUsername()).append(NEWLINE);
    modifiedFields.stream().sorted().forEach(s -> text.append(NEWLINE).append(s));
    return text.toString();
  }

  public boolean findDifferences(Vehicle oldRecord, Vehicle newRecord) {
    try {

      for (Object prop : new BeanMap(oldRecord).keySet()) {
        String propertyName = (String) prop;
        if (EXCLUDE_FIELDS.contains(propertyName)) {
          continue;
        }
        Object oldValue = PropertyUtils.getProperty(oldRecord, propertyName);
        Object newValue = PropertyUtils.getProperty(newRecord, propertyName);

        if (!ObjectUtils.nullSafeEquals(oldValue, newValue))
          modifiedFields.add(toDisplayName(propertyName)
              + (oldRecord.getId() != null ? (oldValue == null ? " (Created)" : " (Updated)")
                  : "")
              + ": " + toDisplayValue(propertyName, newValue));
      }
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    Collections.sort(modifiedFields);
    return !modifiedFields.isEmpty();
  }

  List<String> getModifiedFields() {
    return modifiedFields;
  }
  
  private static String toDisplayName(String propertyName) {
    if (ALT_DISPLAY_NAMES.containsKey(propertyName)) {
      return ALT_DISPLAY_NAMES.get(propertyName);
    }
    List<String> words = findWordsInMixedCase(propertyName);
    String displayName = toTitleCase(words);
    if (org.apache.commons.lang3.StringUtils.containsIgnoreCase(displayName, "ccm")) {
      displayName =
          org.apache.commons.lang3.StringUtils.replaceOnceIgnoreCase(displayName, "ccm", "CCM");
    }
    if (org.apache.commons.lang3.StringUtils.containsIgnoreCase(displayName, "mcf")) {
      displayName =
          org.apache.commons.lang3.StringUtils.replaceOnceIgnoreCase(displayName, "mcf", "MCF");
    }
    return displayName;
  }

  private String toDisplayValue(String propertyName, Object value) {
    if (propertyName.startsWith("camera") && propertyName.endsWith("Installed")) {
      return Vehicle.Label.get((Integer) value).name();
    }
    if (propertyName.equals("tenantId")) {
      Optional<Division> d = divisionRepo.findByTenantIdAndParentIdIsNull((Integer) value);
      return d.isPresent() ? d.get().getName() : "";
    }
    if (org.apache.commons.lang3.StringUtils.equalsAny(propertyName, "divisionId",
        "originalDivisionId")) {
      Optional<Division> d = divisionRepo.findById((Long) value);
      return d.isPresent() ? d.get().getName() : "";
    }
    if (value instanceof Boolean) {
      return value == null ? "" : ((Boolean) value ? "Y" : "N");
    }
    return value == null ? "" : value.toString();
  }

  private static String toTitleCase(List<String> words) {
    List<String> capitalized = new ArrayList<>();
    for (int i = 0; i < words.size(); i++) {
      String currentWord = words.get(i);
      if (i == 0 || !STOP_WORDS.contains(currentWord.toLowerCase())) {
        capitalized.add(capitalizeFirst(currentWord));
      } else {
        capitalized.add(currentWord.toLowerCase());
      }
    }
    return String.join(" ", capitalized);
  }

  private static String capitalizeFirst(String word) {
    return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
  }


  private static List<String> findWordsInMixedCase(String text) {
    Matcher matcher = WORD_FINDER.matcher(text);
    List<String> words = new ArrayList<>();
    while (matcher.find()) {
      words.add(matcher.group(0));
    }
    return words;
  }

  private static Map<String, String> getAltDisplayNames() {
    Map<String, String> altDisplayNames = new HashMap<>();
    altDisplayNames.put("vin", "VIN");
    altDisplayNames.put("unitSerialNumber", "S/N");
    altDisplayNames.put("macAddress", "MAC");
    altDisplayNames.put("inServiceSince", "In Service Date");
    altDisplayNames.put("decommissionedOn", "Decommission Date");
    altDisplayNames.put("tenantId", "Company");
    altDisplayNames.put("divisionId", "Division");
    altDisplayNames.put("originalDivisionId", "Original Division");
    altDisplayNames.put("timezoneOffset", "Timezone");
    altDisplayNames.put("jbus", "JBus");
    return altDisplayNames;
  }
}
