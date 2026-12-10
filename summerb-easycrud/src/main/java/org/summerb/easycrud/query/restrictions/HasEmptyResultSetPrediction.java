package org.summerb.easycrud.query.restrictions;

public interface HasEmptyResultSetPrediction {
  /**
   * @return true if this restriction predicts that query will return empty result set
   */
  boolean isPredictsEmptyResult();
}
