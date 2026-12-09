/*******************************************************************************
 * Copyright 2015-2025 Sergey Karpushin
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.  You may obtain a copy
 * of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the specific language governing permissions and limitations under
 * the License.
 ******************************************************************************/
package org.summerb.easycrud.impl;

import com.google.common.base.Preconditions;
import java.util.List;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.JdbcUpdateAffectedIncorrectNumberOfRowsException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.summerb.easycrud.EasyCrudService;
import org.summerb.easycrud.dao.EasyCrudDao;
import org.summerb.easycrud.dao.EasyCrudDaoInjections;
import org.summerb.easycrud.exceptions.EasyCrudExceptionStrategy;
import org.summerb.easycrud.exceptions.EasyCrudExceptionStrategyDefaultImpl;
import org.summerb.easycrud.exceptions.EasyCrudExceptionStrategyFactory;
import org.summerb.easycrud.exceptions.EasyCrudExceptionStrategyFactoryImpl;
import org.summerb.easycrud.exceptions.EntityNotFoundException;
import org.summerb.easycrud.join_query.JoinQuery;
import org.summerb.easycrud.join_query.JoinQueryFactory;
import org.summerb.easycrud.query.OrderBy;
import org.summerb.easycrud.query.OrderByBuilder;
import org.summerb.easycrud.query.Query;
import org.summerb.easycrud.row.HasAuthor;
import org.summerb.easycrud.row.HasAutoincrementId;
import org.summerb.easycrud.row.HasId;
import org.summerb.easycrud.row.HasTimestamps;
import org.summerb.easycrud.row.HasUuid;
import org.summerb.easycrud.scaffold.EasyCrudScaffold;
import org.summerb.easycrud.sql_builder.FieldsEnlister;
import org.summerb.easycrud.sql_builder.impl.FieldsEnlisterCachingImpl;
import org.summerb.easycrud.sql_builder.impl.FieldsEnlisterImpl;
import org.summerb.easycrud.sql_builder.model.FromAndWhere;
import org.summerb.easycrud.tools.RowCloner;
import org.summerb.easycrud.tools.RowClonerReflectionImpl;
import org.summerb.easycrud.tools.StringIdGenerator;
import org.summerb.easycrud.tools.StringIdGeneratorUuidImpl;
import org.summerb.easycrud.wireTaps.EasyCrudWireTap;
import org.summerb.easycrud.wireTaps.EasyCrudWireTapMode;
import org.summerb.easycrud.wireTaps.EasyCrudWireTapNoOpImpl;
import org.summerb.methodCapturers.PropertyNameResolver;
import org.summerb.methodCapturers.PropertyNameResolverFactory;
import org.summerb.methodCapturers.SerializableFunction;
import org.summerb.security.api.CurrentUserUuidResolver;
import org.summerb.security.api.exceptions.NotAuthorizedException;
import org.summerb.utils.easycrud.api.dto.PagerParams;
import org.summerb.utils.easycrud.api.dto.PaginatedList;
import org.summerb.utils.easycrud.api.dto.Top;

/**
 * Default impl of EasyCrudService, with focus on OOD:OCP principle. In case some logic needs to be
 * changed you can do it via {@link EasyCrudWireTap} interface - you don't need to write another
 * impl of {@link EasyCrudService} each time you need to change its behavior.
 *
 * <p>If your Row implements {@link HasAuthor} interface then this impl requires {@link
 * CurrentUserUuidResolver} to be injected.
 *
 * <p>If your Row implements {@link HasUuid} interface then this impl requires {@link
 * StringIdGenerator} to be injected.
 *
 * @author sergeyk
 * @param <TId> type of id
 * @param <TRow> type of dto (must have {@link HasId} interface
 * @param <TDao> type of dao, must be a subclass of {@link EasyCrudDao}
 */
public class EasyCrudServiceImpl<
        TId extends Comparable<TId>, TRow extends HasId<TId>, TDao extends EasyCrudDao<TId, TRow>>
    implements EasyCrudService<TId, TRow>, InitializingBean {

  protected static final PagerParams TOP_ONE = new Top(1);

  protected TDao dao;
  protected Class<TRow> rowClass;
  protected String rowMessageCode;
  protected EasyCrudExceptionStrategy<TId, TRow> exceptionStrategy;
  protected EasyCrudExceptionStrategyFactory easyCrudExceptionStrategyFactory;
  protected EasyCrudWireTap<TRow> wireTap;
  protected CurrentUserUuidResolver currentUserUuidResolver;
  protected StringIdGenerator stringIdGenerator;
  protected PropertyNameResolverFactory propertyNameResolverFactory;
  protected PropertyNameResolver<TRow> nameResolver;
  protected RowCloner rowCloner;
  protected JoinQueryFactory joinQueryFactory;
  protected FieldsEnlister fieldsEnlister;

  /**
   * Constructor for cases when subclass wants to take full responsibility on instantiation process.
   *
   * <p>When using this constructor please make sure you're properly initializing required
   * dependencies: {@link #dao} and {@link #rowClass}
   */
  protected EasyCrudServiceImpl() {}

  /**
   * This is also for subclasses, mostly for cases when used in conjunction with {@link
   * EasyCrudScaffold#fromService(Class, EasyCrudServiceImpl, String, Object...)}
   */
  protected EasyCrudServiceImpl(Class<TRow> rowClass) {
    this.rowClass = rowClass;
  }

  public EasyCrudServiceImpl(TDao dao, Class<TRow> rowClass) {
    this.dao = dao;
    this.rowClass = rowClass;
  }

  @Override
  public void afterPropertiesSet() throws Exception {
    Preconditions.checkArgument(dao != null, "dao is required");
    Preconditions.checkArgument(rowClass != null, "rowClass is required");

    Preconditions.checkState(
        !HasAuthor.class.isAssignableFrom(rowClass) || currentUserUuidResolver != null,
        "CurrentUserUuidResolver required for those DTOs who implement HasAuthor");

    if (!StringUtils.hasText(rowMessageCode)) {
      rowMessageCode = buildDefaultRowMessageCode(this.rowClass);
    }

    if (wireTap == null) {
      wireTap = buildDefaultWireTap();
    }

    if (easyCrudExceptionStrategyFactory == null) {
      easyCrudExceptionStrategyFactory = new EasyCrudExceptionStrategyFactoryImpl();
    }

    if (exceptionStrategy == null) {
      exceptionStrategy = buildDefaultEasyCrudExceptionStrategy(this.rowMessageCode);
    }

    if (stringIdGenerator == null && HasUuid.class.isAssignableFrom(rowClass)) {
      stringIdGenerator = buildDefaultStringIdGenerator();
    }

    if (rowCloner == null) {
      rowCloner = buildDefaultRowCloner();
    }

    if (fieldsEnlister == null) {
      fieldsEnlister = buildDefaultFieldsEnlister();
    }
  }

  protected FieldsEnlister buildDefaultFieldsEnlister() {
    return new FieldsEnlisterCachingImpl(new FieldsEnlisterImpl());
  }

  protected RowClonerReflectionImpl buildDefaultRowCloner() {
    return new RowClonerReflectionImpl();
  }

  protected String buildDefaultRowMessageCode(Class<TRow> rowClass) {
    return rowClass.getCanonicalName();
  }

  protected EasyCrudWireTap<TRow> buildDefaultWireTap() {
    return new EasyCrudWireTapNoOpImpl<>();
  }

  protected StringIdGeneratorUuidImpl buildDefaultStringIdGenerator() {
    return new StringIdGeneratorUuidImpl();
  }

  protected EasyCrudExceptionStrategy<TId, TRow> buildDefaultEasyCrudExceptionStrategy(
      String rowMessageCode) {
    return easyCrudExceptionStrategyFactory.create(rowMessageCode);
  }

  @Override
  public TRow create(TRow row) {
    TRow ret = null;
    try {
      Preconditions.checkArgument(row != null);

      ret = copyDto(row);

      boolean requiresOnCreate = wireTap.requiresOnCreate();
      if (requiresOnCreate) {
        wireTap.beforeCreate(ret);
      }

      if (ret instanceof HasAuthor hasAuthor) {
        String currentUserUuid = currentUserUuidResolver.getUserUuid();
        hasAuthor.setCreatedBy(currentUserUuid);
        hasAuthor.setModifiedBy(currentUserUuid);
      }

      dao.create(ret);

      if (ret instanceof HasAutoincrementId) {
        Preconditions.checkState(
            ((HasAutoincrementId) ret).getId() != null,
            "For DTO with HasAutoincrementId id field expected to be filled after creation");
      }

      if (ret instanceof HasUuid) {
        Preconditions.checkState(
            stringIdGenerator.isValidId(((HasUuid) ret).getId()),
            "For DTO with HasUuid id field expected to be filled after creation");
      }

      if (requiresOnCreate) {
        wireTap.afterCreate(ret);
      }
      return ret;
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtCreate(t, ret == null ? row : ret);
    }
  }

  @SuppressWarnings("unchecked")
  protected TRow copyDto(TRow row) {
    return (TRow) rowCloner.clone(row);
  }

  @Override
  public TRow update(TRow newVersion) {
    TRow ret = null;
    try {
      Preconditions.checkArgument(newVersion != null);

      TRow currentVersion = null;
      EasyCrudWireTapMode requiresOnUpdate = wireTap.requiresOnUpdate();
      if (requiresOnUpdate == EasyCrudWireTapMode.FULL_DTO_AND_CURRENT_VERSION_NEEDED) {
        currentVersion = dao.findById(newVersion.getId());
        if (currentVersion == null) {
          throw exceptionStrategy.buildNotFoundException(newVersion.getId());
        }
      }

      ret = copyDto(newVersion);

      boolean requiresOnUpdateNeeded = requiresOnUpdate.isNeeded();
      if (requiresOnUpdateNeeded) {
        wireTap.beforeUpdate(currentVersion, ret);
      }

      if (ret instanceof HasAuthor hasAuthor) {
        hasAuthor.setModifiedBy(currentUserUuidResolver.getUserUuid());
      }

      dao.update(ret);

      if (requiresOnUpdateNeeded) {
        wireTap.afterUpdate(currentVersion, ret);
      }
      return ret;
    } catch (JdbcUpdateAffectedIncorrectNumberOfRowsException t) {
      throw exceptionStrategy.affectedIncorrectNumberOfRowsOnUpdate(t, ret);
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtUpdate(t, ret == null ? newVersion : ret);
    }
  }

  @Override
  @Transactional
  public void delete(TRow row) {
    Preconditions.checkArgument(row != null);
    Preconditions.checkArgument(row.getId() != null);
    if (row instanceof HasTimestamps) {
      deleteByIdOptimistic(row.getId(), ((HasTimestamps) row).getModifiedAt());
    } else {
      deleteById(row.getId());
    }
  }

  @Override
  public void deleteById(TId id) throws NotAuthorizedException, EntityNotFoundException {
    TRow existing = null;
    try {
      Preconditions.checkArgument(id != null);

      EasyCrudWireTapMode requiresOnDelete = wireTap.requiresOnDelete();
      if (requiresOnDelete.isDtoNeeded()) {
        existing = dao.findById(id);
        if (existing == null) {
          throw exceptionStrategy.buildNotFoundException(id);
        }
      }

      boolean requiresOnDeleteNeeded = requiresOnDelete.isNeeded();
      if (requiresOnDeleteNeeded) {
        wireTap.beforeDelete(existing);
      }

      int affected = dao.delete(id);
      if (affected != 1) {
        throw exceptionStrategy.buildNotFoundException(id);
      }

      if (requiresOnDeleteNeeded) {
        wireTap.afterDelete(existing);
      }
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtDelete(t, id, existing);
    }
  }

  @Override
  public void deleteByIdOptimistic(TId id, long modifiedAt)
      throws NotAuthorizedException, EntityNotFoundException {
    TRow existing = null;
    try {
      Preconditions.checkArgument(id != null);
      Preconditions.checkState(
          HasTimestamps.class.isAssignableFrom(rowClass),
          "Delete using optimistic lock is not allowed for DTO which doesn't support HasTimestamps");

      EasyCrudWireTapMode requiresOnDelete = wireTap.requiresOnDelete();
      if (requiresOnDelete.isDtoNeeded()) {
        existing = dao.findById(id);
        if (existing == null) {
          throw exceptionStrategy.buildNotFoundException(id);
        }
      }
      boolean requiresOnDeleteNeeded = requiresOnDelete.isNeeded();
      if (requiresOnDeleteNeeded) {
        wireTap.beforeDelete(existing);
      }

      dao.delete(id, modifiedAt);

      if (requiresOnDeleteNeeded) {
        wireTap.afterDelete(existing);
      }
    } catch (JdbcUpdateAffectedIncorrectNumberOfRowsException t) {
      throw exceptionStrategy.affectedIncorrectNumberOfRowsOnDelete(t, existing);
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtDelete(t, id, existing);
    }
  }

  @Override
  public int deleteByQuery(Query<TId, TRow> query) throws NotAuthorizedException {
    try {
      Preconditions.checkArgument(query != null);
      if (query.isGuaranteedToYieldEmptyResultset()) {
        return 0;
      }

      boolean requiresOnDeleteMultiple = wireTap.requiresOnDeleteMultiple();
      EasyCrudWireTapMode requiresOnDelete = wireTap.requiresOnDelete();
      if (!requiresOnDeleteMultiple && requiresOnDelete == EasyCrudWireTapMode.NOT_APPLICABLE) {
        return dao.deleteByQuery(query);
      }

      // NOTE: We're ignoring HasTimestamps feature here because that would require invoking the
      // delete command for each row individually, which kinda defeats the purpose of the ability to
      // delete the bulk of items using a query

      if (wireTap.requiresOnDeleteMultiple()) {
        return deleteByQueryWireTapBatch(query);
      } else {
        return deleteByQueryWireTapIterative(query, requiresOnDelete);
      }
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtDeleteByQuery(t, query);
    }
  }

  protected int deleteByQueryWireTapBatch(Query<TId, TRow> query) {
    List<TRow> toDelete = dao.query(PagerParams.ALL, query).getItems();
    if (toDelete.isEmpty()) {
      return 0;
    }

    wireTap.beforeDelete(toDelete);

    int ret = dao.deleteByQuery(query);

    // NOTE: There is a slight amount of uncertainty in this place. Technically, race condition is
    // possible which will lead to the invocation of wireTap::afterDelete for rows which were not
    // deleted.
    wireTap.afterDelete(toDelete);

    return ret;
  }

  protected int deleteByQueryWireTapIterative(
      Query<TId, TRow> query, EasyCrudWireTapMode requiresOnDelete) {

    if (requiresOnDelete == EasyCrudWireTapMode.ONLY_INVOKE_WIRETAP) {
      wireTap.beforeDelete((TRow) null);
      int ret = dao.deleteByQuery(query);
      wireTap.afterDelete((TRow) null);
      return ret;
    }

    List<TRow> toDelete = dao.query(PagerParams.ALL, query).getItems();
    if (toDelete.isEmpty()) {
      return 0;
    }

    toDelete.forEach(wireTap::beforeDelete);

    int ret = dao.deleteByQuery(query);

    // NOTE: There is a slight amount of uncertainty in this place. Technically, race condition is
    // possible which will lead to the invocation of wireTap::afterDelete for row which were not
    // deleted.

    toDelete.forEach(wireTap::afterDelete);

    return ret;
  }

  @Override
  public TRow findById(TId id) throws NotAuthorizedException {
    try {
      Preconditions.checkArgument(id != null);
      boolean requiresOnRead = wireTap.requiresOnRead();
      if (requiresOnRead) {
        wireTap.beforeRead();
      }

      TRow ret = dao.findById(id);
      if (ret != null && requiresOnRead) {
        wireTap.afterRead(ret);
      }
      return ret;
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtFind(t, id);
    }
  }

  @Override
  public TRow getById(TId id) {
    TRow ret = findById(id);
    if (ret == null) {
      throw new EntityNotFoundException(rowMessageCode, id);
    }
    return ret;
  }

  @Override
  public TRow findOneByQuery(Query<TId, TRow> query) throws NotAuthorizedException {
    try {
      Preconditions.checkArgument(query != null);
      if (query.isGuaranteedToYieldEmptyResultset()) {
        return null;
      }

      boolean requiresOnRead = wireTap.requiresOnRead();
      if (requiresOnRead) {
        wireTap.beforeRead();
      }

      TRow ret = dao.findOneByQuery(query);
      if (ret != null && requiresOnRead) {
        wireTap.afterRead(ret);
      }
      return ret;
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtFind(t, query);
    }
  }

  @Override
  public TRow getOneByQuery(Query<TId, TRow> query) {
    TRow ret = findOneByQuery(query);
    if (ret == null) {
      throw new EntityNotFoundException(rowMessageCode, formatQueryForNotFoundException(query));
    }
    return ret;
  }

  protected <T extends Query<?, ?>> String formatQueryForNotFoundException(T query) {
    if (query == null) {
      return "all";
    }

    if (dao instanceof EasyCrudDaoInjections<?, ?> daoInjections
        && daoInjections.getSqlBuilder() != null) {

      FromAndWhere fromAndWhere =
          daoInjections.getSqlBuilder().fromAndWhere(daoInjections.getTableName(), query);

      return fromAndWhere.getSql();
    }
    return "query";
  }

  @Override
  public PaginatedList<TRow> find(
      PagerParams pagerParams, Query<TId, TRow> optionalQuery, OrderBy... orderBy)
      throws NotAuthorizedException {
    try {
      Preconditions.checkArgument(pagerParams != null, "PagerParams is a must");
      if (optionalQuery != null && optionalQuery.isGuaranteedToYieldEmptyResultset()) {
        return new PaginatedList<>(pagerParams, List.of(), 0);
      }

      boolean requiresOnRead = wireTap.requiresOnRead();
      if (requiresOnRead) {
        wireTap.beforeRead();
      }

      PaginatedList<TRow> ret = dao.query(pagerParams, optionalQuery, orderBy);

      if (wireTap.requiresOnReadMultiple() && ret.getHasItems()) {
        wireTap.afterRead(ret.getItems());
      }
      return ret;
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtFind(t, optionalQuery);
    }
  }

  @Override
  public List<TRow> findPage(
      PagerParams pagerParams, Query<TId, TRow> optionalQuery, OrderBy... orderBy) {
    try {
      Preconditions.checkArgument(pagerParams != null, "PagerParams is a must");
      if (optionalQuery != null && optionalQuery.isGuaranteedToYieldEmptyResultset()) {
        return List.of();
      }

      boolean requiresOnRead = wireTap.requiresOnRead();
      if (requiresOnRead) {
        wireTap.beforeRead();
      }

      List<TRow> ret = dao.queryPage(pagerParams, optionalQuery, orderBy);

      if (wireTap.requiresOnReadMultiple() && !ret.isEmpty()) {
        wireTap.afterRead(ret);
      }
      return ret;
    } catch (Throwable t) {
      throw exceptionStrategy.exceptionAtFind(t, optionalQuery);
    }
  }

  @Override
  public List<TRow> findAll(Query<TId, TRow> optionalQuery, OrderBy... orderBy) {
    return find(PagerParams.ALL, optionalQuery, orderBy).getItems();
  }

  @Override
  public List<TRow> findAll(OrderBy... orderBy) {
    return find(PagerParams.ALL, null, orderBy).getItems();
  }

  @Override
  public TRow findFirstByQuery(Query<TId, TRow> query, OrderBy... orderBy) {
    PaginatedList<TRow> results = find(TOP_ONE, query, orderBy);
    if (results.getItems().isEmpty()) {
      return null;
    }
    return results.getItems().get(0);
  }

  @Override
  public TRow getFirstByQuery(Query<TId, TRow> query, OrderBy... orderBy) {
    TRow result = findFirstByQuery(query, orderBy);
    if (result == null) {
      throw new EntityNotFoundException(rowMessageCode, formatQueryForNotFoundException(query));
    }

    return result;
  }

  @Override
  public List<TRow> getAll(Query<TId, TRow> optionalQuery, OrderBy... orderBy) {
    List<TRow> ret = findAll(optionalQuery, orderBy);
    if (CollectionUtils.isEmpty(ret)) {
      throw new EntityNotFoundException(
          rowMessageCode, formatQueryForNotFoundException(optionalQuery));
    }

    return ret;
  }

  @Override
  public Query<TId, TRow> query() {
    return new Query<>(this);
  }

  @Override
  public Query<TId, TRow> query(String alias) {
    return new Query<>(this, alias);
  }

  @Override
  public JoinQuery<TId, TRow> buildJoinQuery(Query<TId, TRow> query) {
    Preconditions.checkState(
        joinQueryFactory != null, "joinQueryFactory is required for invoking this method");
    Preconditions.checkArgument(query != null, "query required");
    return joinQueryFactory.build(query);
  }

  @Override
  public int count() {
    return count(null);
  }

  @Override
  public int count(Query<TId, TRow> optionalQuery) {
    if (optionalQuery != null && optionalQuery.isGuaranteedToYieldEmptyResultset()) {
      return 0;
    }

    return dao.count(optionalQuery);
  }

  @Override
  public String name(SerializableFunction<TRow, ?> getter) {
    return getNameResolver().resolve(getter);
  }

  @Override
  public OrderByBuilder<TRow> orderBy(SerializableFunction<TRow, ?> getter) {
    return new OrderByBuilder<>(getNameResolver(), getter);
  }

  @Override
  public OrderBy[] parseOrderBy(String semicolonSeparatedValues) {
    if (!StringUtils.hasText(semicolonSeparatedValues)) {
      return null;
    }

    return parseOrderBy(semicolonSeparatedValues.split(";"));
  }

  @Override
  public OrderBy[] parseOrderBy(String[] orderByArrStr) {
    if (orderByArrStr == null || orderByArrStr.length == 0) {
      return null;
    }

    OrderBy[] ret = new OrderBy[orderByArrStr.length];
    for (int i = 0; i < orderByArrStr.length; i++) {
      String orderByStr = orderByArrStr[i];
      ret[i] = OrderBy.parse(orderByStr);
      validateFieldName(ret[i].getFieldName());
    }

    return ret;
  }

  protected void validateFieldName(String fieldName) {
    List<String> fields = fieldsEnlister.findInClass(rowClass);
    Preconditions.checkArgument(
        fields.contains(fieldName), "Field not found in row class: " + rowClass);
  }

  @Override
  public PropertyNameResolver<TRow> getNameResolver() {
    if (nameResolver == null) {
      Preconditions.checkState(
          propertyNameResolverFactory != null,
          "propertyNameResolverFactory is required for this method to work");
      nameResolver = propertyNameResolverFactory.getResolver(rowClass);
    }
    return nameResolver;
  }

  public void setDao(TDao dao) {
    this.dao = dao;
  }

  public RowCloner getRowCloner() {
    return rowCloner;
  }

  @Autowired(required = false)
  public void setRowCloner(RowCloner rowCloner) {
    this.rowCloner = rowCloner;
  }

  public JoinQueryFactory getJoinQueryFactory() {
    return joinQueryFactory;
  }

  @Autowired(required = false)
  public void setJoinQueryFactory(JoinQueryFactory joinQueryFactory) {
    this.joinQueryFactory = joinQueryFactory;
  }

  public FieldsEnlister getFieldsEnlister() {
    return fieldsEnlister;
  }

  @Autowired(required = false)
  public void setFieldsEnlister(FieldsEnlister fieldsEnlister) {
    this.fieldsEnlister = fieldsEnlister;
  }

  public TDao getDao() {
    return dao;
  }

  public CurrentUserUuidResolver getCurrentUserResolver() {
    return currentUserUuidResolver;
  }

  /**
   * Set CurrentUserUuidResolver. This is mandatory and will be used only if Row class implements
   * {@link HasAuthor}. In other cases you don't need to set anything here
   *
   * @param currentUserUuidResolver currentUserUuidResolver
   */
  @Autowired(required = false)
  public void setCurrentUserResolver(CurrentUserUuidResolver currentUserUuidResolver) {
    Preconditions.checkState(rowClass != null, "please set rowClass before calling this method");
    Preconditions.checkArgument(
        !HasAuthor.class.isAssignableFrom(rowClass) || currentUserUuidResolver != null,
        "CurrentUserUuidResolver required for those DTOs who implement HasAuthor");
    this.currentUserUuidResolver = currentUserUuidResolver;
  }

  @Override
  public Class<TRow> getRowClass() {
    return rowClass;
  }

  public EasyCrudExceptionStrategyFactory getEasyCrudExceptionStrategyFactory() {
    return easyCrudExceptionStrategyFactory;
  }

  @Autowired(required = false)
  public void setEasyCrudExceptionStrategyFactory(
      EasyCrudExceptionStrategyFactory easyCrudExceptionStrategyFactory) {
    Preconditions.checkArgument(
        easyCrudExceptionStrategyFactory != null, "easyCrudExceptionStrategyFactory required");
    this.easyCrudExceptionStrategyFactory = easyCrudExceptionStrategyFactory;
  }

  @Override
  public EasyCrudExceptionStrategy<TId, TRow> getExceptionStrategy() {
    return exceptionStrategy;
  }

  /**
   * Set {@link EasyCrudExceptionStrategy}. If nothing set, then {@link
   * EasyCrudExceptionStrategyDefaultImpl} will be used
   *
   * @param exceptionStrategy exceptionStrategy
   */
  @Autowired(required = false)
  public void setExceptionStrategy(EasyCrudExceptionStrategy<TId, TRow> exceptionStrategy) {
    Preconditions.checkArgument(exceptionStrategy != null, "exceptionStrategy required");
    this.exceptionStrategy = exceptionStrategy;
  }

  @Override
  public String getRowMessageCode() {
    return rowMessageCode;
  }

  public void setRowMessageCode(String rowMessageCode) {
    Preconditions.checkArgument(StringUtils.hasText(rowMessageCode), "rowMessageCode required");
    this.rowMessageCode = rowMessageCode;
  }

  @Override
  public EasyCrudWireTap<TRow> getWireTap() {
    return wireTap;
  }

  /**
   * Set {@link EasyCrudWireTap}. If nothing set, then NoOp impl will be used {@link
   * EasyCrudWireTapNoOpImpl}
   *
   * @param wireTap wireTap
   */
  public void setWireTap(EasyCrudWireTap<TRow> wireTap) {
    Preconditions.checkArgument(wireTap != null, "wireTap required");
    this.wireTap = wireTap;
  }

  public StringIdGenerator getStringIdGenerator() {
    return stringIdGenerator;
  }

  /**
   * Set {@link StringIdGenerator}. This is mandatory only when Row class implements {@link
   * HasUuid}. If not set, then {@link StringIdGeneratorUuidImpl} will be used by default.
   *
   * @param stringIdGenerator stringIdGenerator
   */
  public void setStringIdGenerator(StringIdGenerator stringIdGenerator) {
    Preconditions.checkState(rowClass != null, "please set rowClass before calling this method");
    Preconditions.checkArgument(
        !HasUuid.class.isAssignableFrom(rowClass) || stringIdGenerator != null,
        "stringIdGenerator required");
    this.stringIdGenerator = stringIdGenerator;
  }

  public PropertyNameResolverFactory getPropertyNameResolverFactory() {
    return propertyNameResolverFactory;
  }

  @Autowired(required = false)
  public void setPropertyNameResolverFactory(
      PropertyNameResolverFactory propertyNameResolverFactory) {
    this.propertyNameResolverFactory = propertyNameResolverFactory;
  }
}
