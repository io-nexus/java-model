package nexus.io.model.page;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CursorPage<T> implements Serializable {
  private static final long serialVersionUID = 1L;
  private String cursor;
  private Boolean isLast = Boolean.FALSE;
  private List<T> list;
  private Long total;

  public CursorPage() {
  }

  public CursorPage(String cursor, Boolean isLast, List<T> list, Long total) {
    this.cursor = cursor;
    this.isLast = isLast;
    this.list = list;
    this.total = total;
  }

  public static <T> CursorPage<T> empty() {
    return new CursorPage<>(null, true, new ArrayList<>(), 0L);
  }

  public String getCursor() { return cursor; }
  public void setCursor(String cursor) { this.cursor = cursor; }
  public Boolean getIsLast() { return isLast; }
  public void setIsLast(Boolean isLast) { this.isLast = isLast; }
  public List<T> getList() { return list; }
  public void setList(List<T> list) { this.list = list; }
  public Long getTotal() { return total; }
  public void setTotal(Long total) { this.total = total; }
}
