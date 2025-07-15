package se.citerus.dddsample.domain.model.location;

import org.apache.commons.lang3.Validate;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 联合国位置代码（UN/LOCODE）。
 * 这是一个值对象，用于标识全球贸易和运输中的地理位置。
 * 
 * 参考：
 * http://www.unece.org/cefact/locode/
 * http://www.unece.org/cefact/locode/DocColumnDescription.htm#LOCODE
 */
public final class UnLocode implements ValueObject<UnLocode> {

  private String unlocode; // UN位置代码字符串

  // 国家代码恰好是两个字母
  // 位置代码通常是三个字母，但也可能包含数字2-9
  private static final Pattern VALID_PATTERN = Pattern.compile("[a-zA-Z]{2}[a-zA-Z2-9]{3}");

  /**
   * 构造函数。
   *
   * @param countryAndLocation 国家和位置代码字符串
   */
  public UnLocode(final String countryAndLocation) {
    Objects.requireNonNull(countryAndLocation, "Country and location may not be null");
    Validate.isTrue(VALID_PATTERN.matcher(countryAndLocation).matches(),
        countryAndLocation + " is not a valid UN/LOCODE (does not match pattern)");

    this.unlocode = countryAndLocation.toUpperCase();
  }

  /**
   * 获取UN位置代码字符串。
   * 
   * @return 国家代码和位置代码的连接字符串，始终为大写
   */
  public String idString() {
    return unlocode;
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;

    UnLocode other = (UnLocode) o;

    return sameValueAs(other);
  }

  @Override
  public int hashCode() {
    return unlocode.hashCode();
  }

  @Override
  public boolean sameValueAs(UnLocode other) {
    return other != null && this.unlocode.equals(other.unlocode);
  }

  @Override
  public String toString() {
    return idString();
  }

  UnLocode() {
    // Needed by Hibernate
  }

}
