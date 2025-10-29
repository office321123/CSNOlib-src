/*******************************************************************************
 * Copyright 2014 Centre for Development of Advanced Computing(C-DAC), Pune
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/
package in.cdac.medinfo.csnotk.csnolib.luceneindexutils;

import java.io.Serializable;

import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ACTIVE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CHARACTERISTICTYPEID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPTID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_FSN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCEPT_STATE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCRETE_RELATIONSHIP_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.CONCRETE_RELATIONSHIP_EXTENSION_RECORDS_COUNT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.COUNTOFCHILDREN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DATA_DIR;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DEFINITIONSTATUS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESCRIPTION_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESCRIPTION_MODID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DESTINATION;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DISTINCT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.EFFECTIVETIME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.HIERARCHY;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.INDEX_OFFSET;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ISIMMEDIATECHILDREN;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IS_PREFERRED_TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MODIFIERID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MODULEID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.PARENTID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.PREFERRED_NAME;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFERENCEDCOMPONENT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFSETCOUNT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFSETTERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFSET_ID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIPGROUP;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIP_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIP_EXTENSION_RECORDS_COUNT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATIONSHIP_TC_ALL_RECORDS;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_TYPE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_TYPE_ALL;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REL_TYPE_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMANTIC_TAG;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SIMPLEMAP_RECORDS_COUNT;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SIMPLE_MAP_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SIMPLE_MAP_TARGET;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SNOINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SOURCE;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TCINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IDENTIFIER_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TERM;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TYPEID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TYPE;
//Identifier
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.ALTERNATE_IDENTIFIER;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IDENTIFIER_SCHEME_ID;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IDENTIFIER_RECORDS_COUNT;
//INDIA_MODULE_ID
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.INDIA_MODULE_ID;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.Term;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.WildcardQuery;

import in.cdac.medinfo.csnotk.csnolib.commons.DBSchemaMapping;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumLangRefset;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumRelationshipType;
import in.cdac.medinfo.csnotk.csnolib.db.ConnectionManager;
import in.cdac.medinfo.csnotk.csnolib.db.DBUtil;
import in.cdac.medinfo.csnotk.csnolib.exception.IndexException;
import in.cdac.medinfo.csnotk.csnolib.model.CompositeDescription;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.ConcreteRelationship;
import in.cdac.medinfo.csnotk.csnolib.model.Relationship;
import in.cdac.medinfo.csnotk.csnolib.model.RelationshipTC;
import in.cdac.medinfo.csnotk.csnolib.model.SimpleMapRefset;
import in.cdac.medinfo.csnotk.csnolib.model.Identifier;
import in.cdac.medinfo.csnotk.csnolib.service.LookupService;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
import in.cdac.medinfo.csnotk.csnolib.util.SemanticTagBuilder;
import in.cdac.medinfo.csnotk.csnolib.util.SnoDomainUtil;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;
//BooleanQuery for deletion
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.TermQuery;

/**
 * Implementation of index creation functionality with Lucene version 8.7.0.
 * is provided by this class.
 */
public class IndexCreationDeletion implements Serializable{

	private static final String STATEMENT_IS_NOT_CLOSED = "Statement is not closed";

	private static final String PREFERRED_TERM_NOT_FOUND_FOR_SCTID = "preferred term not found for SCTID:";

	private static final String INDEX_GENERATION_PROCESS_COMPLETED = " index generation process completed !!!";

	private static final String INDEX_GENERATION_PROCESS_INTERRUPTED = " index generation process interrupted !!!";

	private static final String NUMBER_OF_RECORDS_WHICH_ARE_INDEXED_TILL_NOW = "Number of records which are indexed till now : ";

	private static final String TOTAL_NUMBER_OF = "Total number of ";

	private static final String INDEX_CREATION_FAILED_FOR  = "Index creation failed for";

	private static final String RECORDS_NEED_TO_BE_INDEXED = " records need to be indexed : ";

	private static final long serialVersionUID = 1L;

	private static Set<String> semanticTagsForIndexing = new HashSet<>();
	private static List<String> relationTypesForIndexing = new ArrayList<>();
	private LookupIndex lookupAgent = new LookupIndex();

	/**
	 * Adds documents to lucene index.
	 *
	 * @param List of {@link CompositeDescription}, {@link Relationship},
	 *             {@link RelationshipTC}
	 * @return {@link IndexWriter}.
	 * @throws Exception
	 */
	// @SuppressWarnings("deprecation")
	@SuppressWarnings("unchecked")
	private <T> IndexWriter addLuceneDocument(List<T> list) throws Exception {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		if (list != null) {
			Document document = null;
			if (!list.isEmpty() && list.get(0) instanceof CompositeDescription) {
				Field id = new StringField(ID, "", Field.Store.YES);
				Field active = new StringField(ACTIVE, "", Field.Store.YES);
				Field conceptId = new StringField(CONCEPTID, "", Field.Store.YES);
				Field typeId = new StringField(TYPEID, "", Field.Store.YES);
				Field term = new TextField(TERM, "", Field.Store.YES);
				Field hierarchy = new StringField(HIERARCHY, "", Field.Store.YES);
				Field preferredTerm = new StringField(IS_PREFERRED_TERM, "", Field.Store.YES);
				Field conceptState = new StringField(CONCEPT_STATE, "", Field.Store.YES);
				Field conceptFSN = new StringField(CONCEPT_FSN, "", Field.Store.YES);
				Field definitionStatus = new StringField(DEFINITIONSTATUS, "", Field.Store.YES);
				Field moduleId = new StringField(DESCRIPTION_MODID, "", Field.Store.YES);
				Field caseSignificanceId = new StringField(DBSchemaMapping.DESCRIPTION_CASE_SIGNIFICANCE_ID, "",
						Field.Store.YES);
				Field languageCode = new StringField(DBSchemaMapping.DESCRIPTION_LANGUAGE_CODE, "", Field.Store.YES);
				Field descriptionEffectiveTime = new StringField(DBSchemaMapping.DESCRIPTION_EFFECTIVE_TIME, "",
						Field.Store.YES);
				Field refsetLangReferenceComponentId = new StringField(
						DBSchemaMapping.REFSETLANG_REFERENCED_COMPONENT_ID, "", Field.Store.YES);
				Field refsetLangReferenceId = new StringField(DBSchemaMapping.REFSETLANG_REFSET_ID, "",
						Field.Store.YES);
				Field refsetLangActive = new StringField(DBSchemaMapping.REFSETLANG_ACTIVE, "", Field.Store.YES);
				Field refsetLangAcceptability = new StringField(DBSchemaMapping.REFSETLANG_ACCEPTABILITY_ID, "",
						Field.Store.YES);
				for (CompositeDescription compositeDescription : (List<CompositeDescription>) list) {
					/* create document to index */

					/*
					 * Create fields to be indexed for document As term need be indexed and to be
					 * shown in results , so use it as a text field. Add fields to document
					 */
					try {
						document = new Document();
						id.setStringValue(compositeDescription.getId());
						document.add(id);
						active.setStringValue(compositeDescription.getActiveStatus() + "");
						document.add(active);
						conceptId.setStringValue(compositeDescription.getConceptId());
						document.add(conceptId);
						typeId.setStringValue(compositeDescription.getType());
						document.add(typeId);
						//Added space for better search
						//Removed in retrieval
						term.setStringValue(compositeDescription.getTerm().replace("(", "( "));
						document.add(term);
						hierarchy.setStringValue(compositeDescription.getHierarchy());
						document.add(hierarchy);
						preferredTerm.setStringValue(compositeDescription.getIsPreferredTerm());
						document.add(preferredTerm);
						conceptState.setStringValue(compositeDescription.getConceptState());
						document.add(conceptState);
						conceptFSN.setStringValue(compositeDescription.getConceptFsn());
						document.add(conceptFSN);
						definitionStatus.setStringValue(compositeDescription.getDefinitionStatus());
						document.add(definitionStatus);
						moduleId.setStringValue(compositeDescription.getModuleId());
						document.add(moduleId);
						caseSignificanceId.setStringValue(compositeDescription.getCaseSId());
						document.add(caseSignificanceId);
						languageCode.setStringValue(compositeDescription.getLangCode());
						document.add(languageCode);
						descriptionEffectiveTime.setStringValue(compositeDescription.getTime() + "");
						document.add(descriptionEffectiveTime);
						refsetLangReferenceComponentId
								.setStringValue(compositeDescription.getRefSetLangMember().getReferencedComponentId());
						document.add(refsetLangReferenceComponentId);
						refsetLangReferenceId.setStringValue(compositeDescription.getRefSetLangMember().getRefSetId());
						document.add(refsetLangReferenceId);
						refsetLangActive
								.setStringValue(compositeDescription.getRefSetLangMember().getActiveStatus() + "");
						document.add(refsetLangActive);
						refsetLangAcceptability
								.setStringValue(compositeDescription.getRefSetLangMember().getAcceptabilityId());
						document.add(refsetLangAcceptability);
						LuceneUtility.indexWriter.addDocument(document);
						// adding semantic tags into Set for storing index
						if (!compositeDescription.getHierarchy().isEmpty())
							semanticTagsForIndexing.add(compositeDescription.getHierarchy());
					} catch (Exception e) {
						if (compositeDescription.getConceptId() != null && compositeDescription.getId() != null) {
							String msg = "";
							if (e.getMessage() != null)
								msg = e.getMessage() + ", ";
							msg = msg + "conceptId: " + compositeDescription.getConceptId() + " , descriptionId: "
									+ compositeDescription.getId();
							logger.error(LoggerUtility.ConsoleWithException, "{}", msg);
							throw new IndexException(msg);
						} else
							throw new Exception(e);
					}
				}
			} else if (!list.isEmpty() && list.get(0) instanceof Relationship) {
				Field effectiveTime = new StringField(EFFECTIVETIME, "", Field.Store.YES);
				Field active = new StringField(ACTIVE, "", Field.Store.YES);
				Field moduleId = new StringField(MODULEID, "", Field.Store.YES);
				Field sourceId = new StringField(SOURCE + CONCEPTID, "", Field.Store.YES);
				Field sourceActive = new StringField(SOURCE + ACTIVE, "", Field.Store.YES);
				Field sourceFSN = new StringField(SOURCE + CONCEPT_FSN, "", Field.Store.YES);
				Field sourcePreferredName = new StringField(SOURCE   + PREFERRED_NAME, "", Field.Store.YES);
				Field sourceDefinitionStatusId = new StringField(SOURCE + DEFINITIONSTATUS, "", Field.Store.YES);
				Field sourceEffectiveTime = new StringField(SOURCE + EFFECTIVETIME, "", Field.Store.YES);
				Field sourceModuleId = new StringField(SOURCE + MODULEID, "", Field.Store.YES);

				Field hierarchy = new StringField(HIERARCHY, "", Field.Store.YES);

				Field destinationId = new StringField(DESTINATION + CONCEPTID, "", Field.Store.YES);
				Field destionationActive = new StringField(DESTINATION + ACTIVE, "", Field.Store.YES);
				Field destionationFSN = new StringField(DESTINATION + CONCEPT_FSN, "", Field.Store.YES);
				Field destionationPreferredName = new StringField(DESTINATION   + PREFERRED_NAME, "", Field.Store.YES);
				Field destionationDefinitionStatusId = new StringField(DESTINATION + DEFINITIONSTATUS, "",
						Field.Store.YES);
				Field destionationEffectiveTime = new StringField(DESTINATION + EFFECTIVETIME, "", Field.Store.YES);
				Field destionationModuleId = new StringField(DESTINATION + MODULEID, "", Field.Store.YES);
				Field relationshipGroup = new StringField(RELATIONSHIPGROUP, "", Field.Store.YES);

				Field typeId = new StringField(TYPE + CONCEPTID, "", Field.Store.YES);
				Field typeActive = new StringField(TYPE + ACTIVE, "", Field.Store.YES);
				Field typeFSN = new StringField(TYPE + CONCEPT_FSN, "", Field.Store.YES);
				Field typePreferredName = new StringField(TYPE   + PREFERRED_NAME, "", Field.Store.YES);
				Field typeDefinitionStatusId = new StringField(TYPE + DEFINITIONSTATUS, "", Field.Store.YES);
				Field typeEffectiveTime = new StringField(TYPE + EFFECTIVETIME, "", Field.Store.YES);
				Field typeModuleId = new StringField(TYPE + MODULEID, "", Field.Store.YES);
				Field characteristicTypeId = new StringField(CHARACTERISTICTYPEID, "", Field.Store.YES);
				Field modifierId = new StringField(MODIFIERID, "", Field.Store.YES);
				for (Relationship relationship : (List<Relationship>) list) {
					try {
						document = new Document();
						effectiveTime.setStringValue(relationship.getTime() + "");
						document.add(effectiveTime);
						active.setStringValue(relationship.getActiveStatus() + "");
						document.add(active);
						moduleId.setStringValue(relationship.getModuleId());
						document.add(moduleId);
						sourceId.setStringValue(relationship.getSourceConcept().getId());
						document.add(sourceId);
						sourceActive.setStringValue(relationship.getSourceConcept().getActiveStatus() + "");
						document.add(sourceActive);
						sourceFSN.setStringValue(relationship.getSourceConcept().getFullySpecifiedName());
						document.add(sourceFSN);
						try {
							sourcePreferredName.setStringValue(relationship.getSourceConcept().getPreferredName(EnumLangRefset.US));
						}catch(SQLException e) {
							logger.error(LoggerUtility.Exception, "{}{}",PREFERRED_TERM_NOT_FOUND_FOR_SCTID,relationship.getSourceConcept().getId());
							sourcePreferredName.setStringValue("N/A");
						}
						document.add(sourcePreferredName);
						sourceDefinitionStatusId
								.setStringValue(relationship.getSourceConcept().getDefinitionStatusId());
						document.add(sourceDefinitionStatusId);
						sourceEffectiveTime.setStringValue(relationship.getSourceConcept().getTime() + "");
						document.add(sourceEffectiveTime);
						sourceModuleId.setStringValue(relationship.getSourceConcept().getModuleId());
						document.add(sourceModuleId);

						// adding hierarchy/ semantic tag in indexing
						hierarchy.setStringValue(SemanticTagBuilder
								.buildSemanticTagFromString(relationship.getSourceConcept().getFullySpecifiedName()));
						document.add(hierarchy);

						destinationId.setStringValue(relationship.getDestinationConcept().getId());
						document.add(destinationId);
						destionationActive.setStringValue(relationship.getDestinationConcept().getActiveStatus() + "");
						document.add(destionationActive);
						destionationFSN.setStringValue(relationship.getDestinationConcept().getFullySpecifiedName());
						try {
							destionationPreferredName.setStringValue(relationship.getDestinationConcept().getPreferredName(EnumLangRefset.US));
						}catch(SQLException e) {
							logger.error(LoggerUtility.Exception, "{}{}",PREFERRED_TERM_NOT_FOUND_FOR_SCTID,relationship.getDestinationConcept().getId());
							destionationPreferredName.setStringValue("N/A");
						}
						document.add(destionationPreferredName);
						document.add(destionationFSN);
						destionationDefinitionStatusId
								.setStringValue(relationship.getDestinationConcept().getDefinitionStatusId());
						document.add(destionationDefinitionStatusId);
						destionationEffectiveTime.setStringValue(relationship.getDestinationConcept().getTime() + "");
						document.add(destionationEffectiveTime);
						destionationModuleId.setStringValue(relationship.getDestinationConcept().getModuleId());
						document.add(destionationModuleId);
						relationshipGroup.setStringValue(relationship.getRelationshipGroup() + "");
						document.add(relationshipGroup);

						typeId.setStringValue(relationship.getType().getId());
						document.add(typeId);
						typeActive.setStringValue(relationship.getType().getActiveStatus() + "");
						document.add(typeActive);
						typeFSN.setStringValue(relationship.getType().getFullySpecifiedName());
						document.add(typeFSN);
						try {
							typePreferredName.setStringValue(relationship.getType().getPreferredName(EnumLangRefset.US));
						}catch(SQLException e) {
							logger.error(LoggerUtility.Exception, "{}{}",PREFERRED_TERM_NOT_FOUND_FOR_SCTID,relationship.getType().getId());
							typePreferredName.setStringValue("N/A");
						}
						document.add(typePreferredName);
						typeDefinitionStatusId.setStringValue(relationship.getType().getDefinitionStatusId());
						document.add(typeDefinitionStatusId);
						typeEffectiveTime.setStringValue(relationship.getType().getTime() + "");
						document.add(typeEffectiveTime);
						typeModuleId.setStringValue(relationship.getType().getModuleId());
						document.add(typeModuleId);
						characteristicTypeId.setStringValue(relationship.getCharacteristicTypeId());
						document.add(characteristicTypeId);
						modifierId.setStringValue(relationship.getModifierId());
						document.add(modifierId);
						LuceneUtility.indexWriter.addDocument(document);
					}catch (Exception e) {
						String msg = "";
						if (relationship.getId() != null) {
							if (relationship.getSourceConcept().getId() == null) {
								if (e.getMessage() != null)
									msg = e.getMessage() + ", ";
								msg = msg + "SourceId is missing from concept/ description file for RelationshipId:"
										+ relationship.getId();
							} else if (relationship.getDestinationConcept().getId() == null) {
								if (e.getMessage() != null)
									msg = e.getMessage() + ", ";
								msg = msg
										+ "DestinationId is missing from concept/ description file for RelationshipId:"
										+ relationship.getId();
							} else if (relationship.getType().getId() == null) {
								if (e.getMessage() != null)
									msg = e.getMessage() + ", ";
								msg = msg + "TypeId is missing from concept/ description file for RelationshipId:"
										+ relationship.getId();
							}
							logger.error(LoggerUtility.ConsoleWithException, "{}", msg);
							throw new IndexException(msg);
						} else
							throw new Exception(e);
					}
				}
			} else if (!list.isEmpty() && list.get(0) instanceof ConcreteRelationship) {
				Field effectiveTime = new StringField(EFFECTIVETIME, "", Field.Store.YES);
				Field active = new StringField(ACTIVE, "", Field.Store.YES);
				Field moduleId = new StringField(MODULEID, "", Field.Store.YES);
				Field sourceId = new StringField(SOURCE + CONCEPTID, "", Field.Store.YES);
				Field sourceActive = new StringField(SOURCE + ACTIVE, "", Field.Store.YES);
				Field sourceFSN = new StringField(SOURCE + CONCEPT_FSN, "", Field.Store.YES);
				Field sourceDefinitionStatusId = new StringField(SOURCE + DEFINITIONSTATUS, "", Field.Store.YES);
				Field sourceEffectiveTime = new StringField(SOURCE + EFFECTIVETIME, "", Field.Store.YES);
				Field sourceModuleId = new StringField(SOURCE + MODULEID, "", Field.Store.YES);

				Field hierarchy = new StringField(HIERARCHY, "", Field.Store.YES);
				Field destinationId = new StringField(DESTINATION + CONCEPTID, "", Field.Store.YES);
				Field concreteValuePrefix = new StringField("valueWithPrefix", "", Field.Store.YES);
				Field dataType = new StringField("dataType", "", Field.Store.YES);

				Field relationshipGroup = new StringField(RELATIONSHIPGROUP, "", Field.Store.YES);

				Field typeId = new StringField(TYPE + CONCEPTID, "", Field.Store.YES);
				Field typeActive = new StringField(TYPE + ACTIVE, "", Field.Store.YES);
				Field typeFSN = new StringField(TYPE + CONCEPT_FSN, "", Field.Store.YES);
				Field typeDefinitionStatusId = new StringField(TYPE + DEFINITIONSTATUS, "", Field.Store.YES);
				Field typeEffectiveTime = new StringField(TYPE + EFFECTIVETIME, "", Field.Store.YES);
				Field typeModuleId = new StringField(TYPE + MODULEID, "", Field.Store.YES);
				Field characteristicTypeId = new StringField(CHARACTERISTICTYPEID, "", Field.Store.YES);
				Field modifierId = new StringField(MODIFIERID, "", Field.Store.YES);
				for (ConcreteRelationship relationship : (List<ConcreteRelationship>) list) {
					try {
						document = new Document();
						effectiveTime.setStringValue(relationship.getTime() + "");
						document.add(effectiveTime);
						active.setStringValue(relationship.getActiveStatus() + "");
						document.add(active);
						moduleId.setStringValue(relationship.getModuleId());
						document.add(moduleId);
						sourceId.setStringValue(relationship.getSourceConcept().getId());
						document.add(sourceId);
						sourceActive.setStringValue(relationship.getSourceConcept().getActiveStatus() + "");
						document.add(sourceActive);
						sourceFSN.setStringValue(relationship.getSourceConcept().getFullySpecifiedName());
						document.add(sourceFSN);
						sourceDefinitionStatusId
								.setStringValue(relationship.getSourceConcept().getDefinitionStatusId());
						document.add(sourceDefinitionStatusId);
						sourceEffectiveTime.setStringValue(relationship.getSourceConcept().getTime() + "");
						document.add(sourceEffectiveTime);
						sourceModuleId.setStringValue(relationship.getSourceConcept().getModuleId());
						document.add(sourceModuleId);

						// adding hierarchy/ semantic tag in indexing
						hierarchy.setStringValue(SemanticTagBuilder
								.buildSemanticTagFromString(relationship.getSourceConcept().getFullySpecifiedName()));
						document.add(hierarchy);

						destinationId.setStringValue(relationship.getDestinationValue());
						document.add(destinationId);

						if (relationship.getDestinationValue().contains("#"))
							dataType.setStringValue("DECIMAL");
						else
							dataType.setStringValue("STRING");
						document.add(dataType);

						concreteValuePrefix.setStringValue(relationship.getDestinationValueWithPrefix());
						document.add(concreteValuePrefix);

						relationshipGroup.setStringValue(relationship.getRelationshipGroup() + "");
						document.add(relationshipGroup);

						typeId.setStringValue(relationship.getType().getId());
						document.add(typeId);
						typeActive.setStringValue(relationship.getType().getActiveStatus() + "");
						document.add(typeActive);
						typeFSN.setStringValue(relationship.getType().getFullySpecifiedName());
						document.add(typeFSN);
						typeDefinitionStatusId.setStringValue(relationship.getType().getDefinitionStatusId());
						document.add(typeDefinitionStatusId);
						typeEffectiveTime.setStringValue(relationship.getType().getTime() + "");
						document.add(typeEffectiveTime);
						typeModuleId.setStringValue(relationship.getType().getModuleId());
						document.add(typeModuleId);
						characteristicTypeId.setStringValue(relationship.getCharacteristicTypeId());
						document.add(characteristicTypeId);
						modifierId.setStringValue(relationship.getModifierId());
						document.add(modifierId);
						LuceneUtility.indexWriter.addDocument(document);
					} catch (Exception e) {
						String msg = "";
						if (relationship.getId() != null) {
							if (relationship.getSourceConcept().getId() == null) {
								if (e.getMessage() != null)
									msg = e.getMessage() + ", ";
								msg = msg + "SourceId is missing from concept/ description file for RelationshipId:"
										+ relationship.getId();
							} else if (relationship.getDestinationValue() == null) {
								if (e.getMessage() != null)
									msg = e.getMessage() + ", ";
								msg = msg
										+ "DestinationValue is missing from concept/ description file for RelationshipId:"
										+ relationship.getId();
							} else if (relationship.getType().getId() == null) {
								if (e.getMessage() != null)
									msg = e.getMessage() + ", ";
								msg = msg + "TypeId is missing from concept/ description file for RelationshipId:"
										+ relationship.getId();
							}
							logger.error(LoggerUtility.ConsoleWithException, "{}", msg);
							throw new IndexException(msg + "caused By" + e.getMessage());
						} else
							throw new Exception(e);
					}
				}
			}
			// *******************************
			else if (!list.isEmpty() && list.get(0) instanceof SimpleMapRefset) {
				Field id = new StringField(ID, "", Field.Store.YES);
				Field effectiveTime = new StringField(EFFECTIVETIME, "", Field.Store.YES);
				Field active = new StringField(ACTIVE, "", Field.Store.YES);
				Field moduleId = new StringField(MODULEID, "", Field.Store.YES);
				Field refsetId = new StringField(REFSET_ID, "", Field.Store.YES);
				Field referencedComponentId = new StringField(REFERENCEDCOMPONENT + CONCEPTID, "", Field.Store.YES);
				Field referencedComponentActive = new StringField(REFERENCEDCOMPONENT + ACTIVE, "", Field.Store.YES);
				Field referencedComponentFSN = new StringField(REFERENCEDCOMPONENT + CONCEPT_FSN, "", Field.Store.YES);
				Field referencedComponentDefinitionStatusId = new StringField(REFERENCEDCOMPONENT + DEFINITIONSTATUS,
						"", Field.Store.YES);
				Field referencedComponentEffectiveTime = new StringField(REFERENCEDCOMPONENT + EFFECTIVETIME, "",
						Field.Store.YES);
				Field referencedComponentModuleId = new StringField(REFERENCEDCOMPONENT + MODULEID, "",
						Field.Store.YES);
				Field mapTarget = new StringField(SIMPLE_MAP_TARGET, "", Field.Store.YES);
				for (SimpleMapRefset simpleMapRefset : (List<SimpleMapRefset>) list) {
					document = new Document();
					id.setStringValue(simpleMapRefset.getId() + "");
					document.add(id);
					effectiveTime.setStringValue(simpleMapRefset.getTime() + "");
					document.add(effectiveTime);
					active.setStringValue(simpleMapRefset.getActiveStatus() + "");
					document.add(active);
					moduleId.setStringValue(simpleMapRefset.getModuleId());
					document.add(moduleId);
					refsetId.setStringValue(simpleMapRefset.getRefSetId());
					document.add(refsetId);
					referencedComponentId.setStringValue(simpleMapRefset.getreferencedComponent().getId());
					document.add(referencedComponentId);
					referencedComponentActive
							.setStringValue(simpleMapRefset.getreferencedComponent().getActiveStatus() + "");
					document.add(referencedComponentActive);
					referencedComponentFSN
							.setStringValue(simpleMapRefset.getreferencedComponent().getFullySpecifiedName());
					document.add(referencedComponentFSN);
					referencedComponentDefinitionStatusId
							.setStringValue(simpleMapRefset.getreferencedComponent().getDefinitionStatusId());
					document.add(referencedComponentDefinitionStatusId);
					referencedComponentEffectiveTime
							.setStringValue(simpleMapRefset.getreferencedComponent().getTime() + "");
					document.add(referencedComponentEffectiveTime);
					referencedComponentModuleId.setStringValue(simpleMapRefset.getreferencedComponent().getModuleId());
					document.add(referencedComponentModuleId);
					mapTarget.setStringValue(simpleMapRefset.getMapTarget() + "");
					document.add(mapTarget);

					LuceneUtility.indexWriter.addDocument(document);
				}
			}
			// *******************************
			else if (!list.isEmpty() && list.get(0) instanceof Identifier) {
				Field alternateIdentifier = new StringField(ALTERNATE_IDENTIFIER, "", Field.Store.YES);
				Field effectiveTime = new StringField(EFFECTIVETIME, "", Field.Store.YES);
				Field active = new StringField(ACTIVE, "", Field.Store.YES);
				Field moduleId = new StringField(MODULEID, "", Field.Store.YES);
				Field identifierSchemeId = new StringField(IDENTIFIER_SCHEME_ID, "", Field.Store.YES);
				Field referencedComponentId = new StringField(REFERENCEDCOMPONENT + ID, "", Field.Store.YES);
				for (Identifier identifierObj : (List<Identifier>) list) {
					document = new Document();
					alternateIdentifier.setStringValue(identifierObj.getAlternateIdentifier());
					document.add(alternateIdentifier);
					effectiveTime.setStringValue(identifierObj.getTime() + "");
					document.add(effectiveTime);
					active.setStringValue(identifierObj.getActiveStatus() + "");
					document.add(active);
					moduleId.setStringValue(identifierObj.getModuleId());
					document.add(moduleId);
					identifierSchemeId.setStringValue(identifierObj.getIdentifierSchemeId() + "");
					document.add(identifierSchemeId);
					referencedComponentId.setStringValue(identifierObj.getReferencedComponentId() + "");
					document.add(referencedComponentId);

					LuceneUtility.indexWriter.addDocument(document);
				}
			} else if (!list.isEmpty() && list.get(0) instanceof RelationshipTC) {
				Field parentId = new StringField(PARENTID, "", Field.Store.YES);
				Field childId = new StringField(ID, "", Field.Store.YES);
				Field childFSN = new TextField(CONCEPT_FSN, "", Field.Store.YES);
				Field childPreferredName = new TextField(PREFERRED_NAME, "", Field.Store.YES);
				Field childDefinitionStatusId = new StringField(DEFINITIONSTATUS, "", Field.Store.YES);
				Field childActiveStatus = new StringField(ACTIVE, "", Field.Store.YES);
				Field childEffectiveTime = new StringField(EFFECTIVETIME, "", Field.Store.YES);
				Field childModuleId = new StringField(DESCRIPTION_MODID, "", Field.Store.YES);
				Field countOfChildrens = new StringField(COUNTOFCHILDREN, "", Field.Store.YES);
				Field isImmediateChildren = new StringField(ISIMMEDIATECHILDREN, "", Field.Store.YES);
				for (RelationshipTC relationship : (List<RelationshipTC>) list) {
					document = new Document();
					parentId.setStringValue(relationship.getParentId());
					document.add(parentId);
					childId.setStringValue(relationship.getChildConcept().getId());
					document.add(childId);
					childFSN.setStringValue(relationship.getChildConcept().getFullySpecifiedName());
					document.add(childFSN);
                    try {
                        childPreferredName.setStringValue(relationship.getChildConcept().getPreferredName(EnumLangRefset.US));
                    }catch(SQLException e) {
                        logger.error(LoggerUtility.Exception, "{}{}", PREFERRED_TERM_NOT_FOUND_FOR_SCTID,relationship.getChildConcept().getId());
                        childPreferredName.setStringValue("N/A");
                    }
					document.add(childPreferredName);
					childDefinitionStatusId.setStringValue(relationship.getChildConcept().getDefinitionStatusId());
					document.add(childDefinitionStatusId);
					childActiveStatus.setStringValue(relationship.getChildConcept().getActiveStatus() + "");
					document.add(childActiveStatus);
					childEffectiveTime.setStringValue(relationship.getChildConcept().getTime() + "");
					document.add(childEffectiveTime);
					childModuleId.setStringValue(relationship.getChildConcept().getModuleId());
					document.add(childModuleId);
					countOfChildrens.setStringValue(relationship.getCountOfChildrens() + "");
					document.add(countOfChildrens);
					isImmediateChildren.setStringValue(relationship.getIsImmediateChildren() + "");
					document.add(isImmediateChildren);
					LuceneUtility.indexWriter.addDocument(document);
				}
			}
		}
		return LuceneUtility.indexWriter;
	}


	/**
	 * *@param refsetId Identifier of Refset Lucene index creation utility.
	 */
	public boolean createIndex(String refsetId, Set<String> moduleIdSet, boolean isIdentifierPresent, boolean isconcreteRelPresent) {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		Statement statement = null;
		Connection connection = null;
		try {
			logger.info(LoggerUtility.ConsoleWithLog, "Loading System Properties ...");
			PropertyReader.loadSystemProperties();
			SnoDomainUtil domainUtil = new SnoDomainUtil();
			logger.info(LoggerUtility.ConsoleWithLog, "Reading database properties ...");
			try {
				connection = ConnectionManager.getConnection();
				statement = connection.createStatement();
				logger.info(LoggerUtility.ConsoleWithLog, "Database Path : {}" , PropertyReader.getProperty(DATA_DIR));
			} catch (SQLException e) {
				logger.error(LoggerUtility.ConsoleWithException, "Database connection Failed ...");
				return false;
			}
            //Index creation begins
			if (!"".equalsIgnoreCase(refsetId) && refsetId != null) {
				boolean indexCheck = this.createIndex(refsetId, statement, domainUtil, moduleIdSet);
                if(indexCheck)
                    return true;
                else {
                    logger.error(LoggerUtility.ConsoleWithException, "{} {}", INDEX_CREATION_FAILED_FOR, refsetId );
                    return false;
                }
			} else {

				boolean indexCheck = true;
                //Text Definition
				if (moduleIdSet == null)
					indexCheck = this.createIndex(DBSchemaMapping.TEXTDEFINITION, statement, domainUtil, null);

                //Description
                if(indexCheck)
                    indexCheck = this.createIndex(DBSchemaMapping.DESCRIPTION, statement, domainUtil, moduleIdSet);
                else {
                    logger.error(LoggerUtility.ConsoleWithException, "{} {}", INDEX_CREATION_FAILED_FOR, DBSchemaMapping.TEXTDEFINITION );
                    return false;
                }
                //Semantic Tags
                if(indexCheck)
                    indexCheck = this.createSemanticTagsIndex();
                else {
                    logger.error(LoggerUtility.ConsoleWithException, "{} {}", INDEX_CREATION_FAILED_FOR, DBSchemaMapping.DESCRIPTION );
                    return false;
                }
                //Relationship
                if(indexCheck)
                    indexCheck = this.createIndex(DBSchemaMapping.RELATIONSHIP, statement, domainUtil, moduleIdSet);
                else {
                    logger.error(LoggerUtility.ConsoleWithException, "{} Semantic Tags", INDEX_CREATION_FAILED_FOR );
                    return false;
                }
                if(!indexCheck) {
                    logger.error(LoggerUtility.ConsoleWithException, "{} {}", INDEX_CREATION_FAILED_FOR, DBSchemaMapping.RELATIONSHIP );
                    return false;
                }
                else {
                    if (isconcreteRelPresent) {
                        //Concrete Relationship
                        indexCheck = this.createIndex(DBSchemaMapping.CONCRETE_RELATIONSHIP, statement, domainUtil, moduleIdSet);
                        if(!indexCheck) {
                            logger.error(LoggerUtility.ConsoleWithException, "{} {}", INDEX_CREATION_FAILED_FOR, DBSchemaMapping.CONCRETE_RELATIONSHIP );
                            return false;
                        }
                    }
                    //Transclosure
                    indexCheck = this.createIndex(DBSchemaMapping.TRANSCLOSURE, statement, domainUtil, moduleIdSet);
                }
                //Relation Types
                if(indexCheck)
                    indexCheck = this.createRelationTypesIndex();
                else {
                    logger.error(LoggerUtility.ConsoleWithException, "{} {}", INDEX_CREATION_FAILED_FOR, DBSchemaMapping.TRANSCLOSURE );
                    return false;
                }
                if(!indexCheck) {
                    logger.error(LoggerUtility.ConsoleWithException, "{} Relation Types", INDEX_CREATION_FAILED_FOR );
                    return false;
                }
                else {
                    if (isIdentifierPresent) {
                        //Identifier
                        indexCheck = this.createIndex(DBSchemaMapping.IDENTIFIER, statement, domainUtil, moduleIdSet);
                        if(!indexCheck) {
                            logger.error(LoggerUtility.ConsoleWithException, "{} {}", INDEX_CREATION_FAILED_FOR, DBSchemaMapping.IDENTIFIER );
                            return false;
                        }
                    }
                }
                //Index creation successful
                return true;

			}
		} catch (IOException | SQLException | java.text.ParseException e) {
			if (e instanceof IOException) {
				logger.error(LoggerUtility.ConsoleWithException, "Reading writing issue ...");
			} else if (e instanceof SQLException) {
				logger.error(LoggerUtility.ConsoleWithException, "Database connection issue, Database may already be in use.. ");
			} else if (e instanceof java.text.ParseException) {
				logger.error(LoggerUtility.ConsoleWithException, "Date parsing error occurred... ");
			}
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		} catch (Exception e) {
			logger.error(LoggerUtility.ConsoleWithException, LoggerUtility.createErrorMessage(e));
			logger.error(LoggerUtility.ConsoleWithException, "Exceptions occurred during indexing... {}",e.getMessage());
			return false;
		} finally {
			try {
				if (statement != null)
					DBUtil.closeStatement(statement);
				if (connection != null)
					connection.close();
			} catch (SQLException e) {
				logger.error(LoggerUtility.Exception, STATEMENT_IS_NOT_CLOSED);
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
		}
	}

	/**
	 * Releases Lucene resource like indexWriter, indexDirectory, indexConfig for
	 * multiple read/write operations.
	 */
	private void releaseLuceneResources() {
		LuceneUtility.indexWriter = null;
		LuceneUtility.indexDirectory = null;
		LuceneUtility.indexConfig = null; // we need to make it null otherwise it throws exception
	}

	/**
	 * For Deleting the old created index of extension.
	 *
	 * @param refsetId Identifier of Refset
	 */
	private void deleteExtensionDocument(final String refsetId, final String moduleId, final String queryConstant)
			throws IOException {
		try {
			this.releaseLuceneResources();
			Query query = new WildcardQuery(new Term(queryConstant, moduleId));// module id 13941000189108
			LuceneUtility.indexWriter = LuceneUtility.getIndexWriter(refsetId);
			LuceneUtility.indexWriter.deleteDocuments(query);
		} finally {
			LuceneUtility.getIndexWriter(refsetId).commit();
			LuceneUtility.getIndexWriter(refsetId).close();
			this.releaseLuceneResources();

		}
	}


	/**
	 * Gets count of total number of rows in specified table.
	 *
	 * @param refsetId   pass refsetId/table name.
	 * @param statement  Object of {@link Statement} class
	 * @return totalRecords
	 * 					the total number of rows in a table.
     *                  if -1 is returned, process has encountered some problem.
	 */
    private long getTotalRecords( String refsetId, Statement statement ) {
    	Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
    	long totalRecords = 0;
        try {
			if (DBSchemaMapping.SIMPLEMAP.equalsIgnoreCase(refsetId)
			        || DBSchemaMapping.DESCRIPTION.equalsIgnoreCase(refsetId)
			        || DBSchemaMapping.RELATIONSHIP.equalsIgnoreCase(refsetId)
			        || DBSchemaMapping.TRANSCLOSURE.equalsIgnoreCase(refsetId)
			        || DBSchemaMapping.TEXTDEFINITION.equalsIgnoreCase(refsetId)
			        || DBSchemaMapping.IDENTIFIER.equalsIgnoreCase(refsetId)
			        || DBSchemaMapping.CONCRETE_RELATIONSHIP.equalsIgnoreCase(refsetId))
			    totalRecords = DBUtil.getTotalRows(refsetId, statement, null);
			else
			    totalRecords = DBUtil.getTotalRefsetRows(refsetId, statement);
		} catch (SQLException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			totalRecords = -1;
		}

        return totalRecords;
    }

	/**
	 * For deleting the old created index of extension and return
     * the number of records updated in database.
	 *
	 * @param moduleIdSet   Object of {@link String} class, pass when updation of index
     *                      is required otherwise null.
	 * @param refsetId      pass refsetId/table name.
	 * @param statement     Object of {@link Statement} class.
	 * @return extensionUpdateCount
     *                      count of records updated in extension.
     *                      if -1 is returned, process has encountered some problem.
	 */
    private int deleteExtensionDocumentGetExtensionUpdateCount( Set<String> moduleIdSet,  String refsetId, Statement statement ) {
    	Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
    	int extensionUpdateCount = 0;
        HashMap<String, String> refsetIdList = null;
        try {
			if (DBSchemaMapping.DESCRIPTION.equalsIgnoreCase(refsetId)
			        || DBSchemaMapping.TEXTDEFINITION.equalsIgnoreCase(refsetId)) {
			    if (moduleIdSet != null && !moduleIdSet.isEmpty()) {
			        for (String moduleId : moduleIdSet) {
			            deleteExtensionDocument(SNOINDEX, moduleId, DESCRIPTION_MODID);
			            extensionUpdateCount = extensionUpdateCount
			                + (int) DBUtil.getTotalRows(refsetId, statement, moduleId);
			        }
			    }
			} else if (DBSchemaMapping.IDENTIFIER.equalsIgnoreCase(refsetId)) {
			    if (moduleIdSet != null && !moduleIdSet.isEmpty()) {
			        for (String moduleId : moduleIdSet) {
			            deleteExtensionDocument(IDENTIFIER_INDEX, moduleId, MODULEID);
			            //For count
			            //moduleId unused for Identifier file;tableName is enough
			            //might change in future
			            extensionUpdateCount = extensionUpdateCount
			                + (int) DBUtil.getTotalRows(refsetId, statement, moduleId);
			        }
			    }
			} else if (DBSchemaMapping.RELATIONSHIP.equalsIgnoreCase(refsetId)) {
			    if (moduleIdSet != null && !moduleIdSet.isEmpty()) {
			        for (String moduleId : moduleIdSet) {
			            deleteExtensionDocument(RELATION_INDEX, moduleId, MODULEID);
			        }
			        extensionUpdateCount = RELATIONSHIP_EXTENSION_RECORDS_COUNT;
			    }
			} else if (DBSchemaMapping.CONCRETE_RELATIONSHIP.equalsIgnoreCase(refsetId)) {
			    if (moduleIdSet != null && !moduleIdSet.isEmpty()) {
			        // for setting ext update count and offset
			        extensionUpdateCount = CONCRETE_RELATIONSHIP_EXTENSION_RECORDS_COUNT;
			    }
			} else if (DBSchemaMapping.TRANSCLOSURE.equalsIgnoreCase(refsetId)) {
			    if (moduleIdSet != null && !moduleIdSet.isEmpty()) {
			        for (String moduleId : moduleIdSet) {
			            deleteExtensionDocument(TCINDEX, moduleId, DESCRIPTION_MODID);
			            extensionUpdateCount = extensionUpdateCount
			                + (int) DBUtil.getTotalRows(DBSchemaMapping.TRANSCLOSURE, statement, moduleId);
			        }
			    }
			} else if (DBSchemaMapping.SIMPLEMAP.equalsIgnoreCase(refsetId)) {
			    if (moduleIdSet != null && !moduleIdSet.isEmpty()) {
			        for (String moduleId : moduleIdSet) {
			            deleteExtensionDocument(SIMPLE_MAP_INDEX, moduleId, MODULEID);
			        }
			        extensionUpdateCount = SIMPLEMAP_RECORDS_COUNT;
			    }
			} else {
			    if (DBSchemaMapping.REFSET.equalsIgnoreCase(refsetId)) {
			        refsetIdList = new HashMap<>();
			        for (String m : moduleIdSet)
			            refsetIdList = DBUtil.getDistinctRefsetId(m, null, statement);
			        if (refsetIdList.isEmpty() || refsetIdList == null)
			            return -1;

			        for (String refset : refsetIdList.keySet())
			            deleteRefsetDocument(refset);
			        this.addDistinctRefsetForIndexing(refsetIdList, REFINDEX);
			    } else if (DBSchemaMapping.cREFSET.equalsIgnoreCase(refsetId)) {
			        refsetIdList = new HashMap<>();
			        for (String m : moduleIdSet)
			            refsetIdList = DBUtil.getDistinctcRefsetId(m, statement);
			        if (refsetIdList.isEmpty() || refsetIdList == null || refsetIdList.size() < 1)
			            return -1;
			        for (String refset : refsetIdList.keySet())
			            deleteRefsetDocument(refset);
			        this.addDistinctRefsetForIndexing(refsetIdList, REFINDEX);
			    } else {
			        refsetIdList = DBUtil.getDistinctRefsetId(null, refsetId, statement);
			        deleteRefsetDocument(refsetId);
			        addDistinctRefsetForIndexing(refsetIdList, refsetId);
			    }
			}
		} catch (IOException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
            return -1;
		} catch (SQLException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
            return -1;
		}
        return extensionUpdateCount;
    }

	/**
	 * Displays total number of records that need to be indexed
     * and returns whether extension is selected or not.
	 *
	 * @param moduleIdSet               Object of {@link String} class, pass when updation of index
     *                                  is required otherwise null.
	 * @param refsetId                  pass refsetId/table name.
	 * @param extensionUpdateCount      count of records updated in extension.
	 * @param totalRecords              count of records in a table.
	 * @return isExtensionSelected
     *                      returns true/false whether extension is selected.
	 */
    private boolean displayTotalIndexGetIsExtensionSelected( Set<String> moduleIdSet, String refsetId, int extensionUpdateCount, long totalRecords ) {
        Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
        boolean isExtensionSelected = false;
        if (moduleIdSet != null && !moduleIdSet.isEmpty() && !refsetId.equalsIgnoreCase(DBSchemaMapping.REFSET)
                && !refsetId.equalsIgnoreCase(DBSchemaMapping.cREFSET)) {
            logger.info(LoggerUtility.ConsoleWithLog, "{}{}{}{}",
                TOTAL_NUMBER_OF , getProcessOrIndexName(refsetId, true), RECORDS_NEED_TO_BE_INDEXED , extensionUpdateCount);
            isExtensionSelected = true;
        } else {
            logger.info(LoggerUtility.ConsoleWithLog, "{}{}{}{}",TOTAL_NUMBER_OF , getProcessOrIndexName(refsetId, true) , RECORDS_NEED_TO_BE_INDEXED , totalRecords);
            isExtensionSelected = checkIsExtension(getProcessOrIndexName( refsetId, true ));
        }
        return isExtensionSelected;
    }

	/**
	 * Maps refsetId with its process name (needed for display purpose)
     * or the index name (needed by getIndexWriter()).
	 *
	 * @param refsetId         pass refsetId/table name.
	 * @param processOrIndex   if true, return process name
     *                         if false, return index name.
	 * @return String          returns either process name or index name.
	 */
    private String getProcessOrIndexName( String refsetId, boolean processOrIndex ) {
        String indexProcessFor, indexForIndexWriter;
        if (DBSchemaMapping.DESCRIPTION.equalsIgnoreCase(refsetId)) {
            indexProcessFor = "Description";
            indexForIndexWriter = SNOINDEX;
        }
        else if( DBSchemaMapping.TEXTDEFINITION.equalsIgnoreCase(refsetId)) {
            indexProcessFor = "Text Definition";
            indexForIndexWriter = SNOINDEX;
        }
        else if (DBSchemaMapping.RELATIONSHIP.equalsIgnoreCase(refsetId)) {
            indexProcessFor = "Relationship";
            indexForIndexWriter = RELATION_INDEX;
        }
        else if (DBSchemaMapping.IDENTIFIER.equalsIgnoreCase(refsetId)) {
            indexProcessFor = "Identifier";
            indexForIndexWriter = IDENTIFIER_INDEX;
        }
        else if (DBSchemaMapping.CONCRETE_RELATIONSHIP.equalsIgnoreCase(refsetId)) {
            indexProcessFor = "Concrete_Relationship";
            indexForIndexWriter = RELATION_INDEX;
        }
        else if (DBSchemaMapping.TRANSCLOSURE.equalsIgnoreCase(refsetId)) {
            indexProcessFor = "Transclosure";
            indexForIndexWriter = TCINDEX;
        }
        else if (DBSchemaMapping.SIMPLEMAP.equalsIgnoreCase(refsetId)) {
            indexProcessFor = "Simple Map";
            indexForIndexWriter = SIMPLE_MAP_INDEX;
        }
        else {
            if (DBSchemaMapping.REFSET.equalsIgnoreCase(refsetId)) {
                indexProcessFor = "Refset";
                indexForIndexWriter = REFINDEX;
            }
            else if (DBSchemaMapping.cREFSET.equalsIgnoreCase(refsetId)) {
                indexProcessFor = "cRefset";
                indexForIndexWriter = REFINDEX;
            }
            else {
                indexProcessFor = refsetId;
                indexForIndexWriter = REFINDEX;
            }
        }

        if( processOrIndex )
            return indexProcessFor;
        else
            return indexForIndexWriter;
    }

	/**
	 * Lucene index creation/updation utility.
	 *
	 * @param refsetId   pass refsetId/table name.
	 * @param statement  Object of {@link Statement} class
	 * @param domainUtil Object of {@link SnoDomainUtil} class
	 * @param moduleId   Object of {@link String} class, pass when updation of index
	 *                   is required otherwise null.
	 * @return boolean return true/false on success/failure respectively
	 * @throws Exception
	 */
	private boolean createIndex(String refsetId, Statement statement, SnoDomainUtil domainUtil, Set<String> moduleIdSet)
			throws Exception {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		if (refsetId == null || statement == null || domainUtil == null)
			return false;
		long offset = 0;
		long indexOffset = INDEX_OFFSET;
		long totalRecords = 0;
		String indexProcessFor = "";
		int extensionUpdateCount = 0;
		boolean isExtensionSelected= false;
		try {
            //Fetch totalRecords
            totalRecords = getTotalRecords( refsetId, statement );
            if( totalRecords == -1)
            	return false;

            //Delete extension document (if exists) and return extensionUpdateCount
            extensionUpdateCount = deleteExtensionDocumentGetExtensionUpdateCount( moduleIdSet, refsetId, statement);
            if( extensionUpdateCount == -1)
            	return false;
            if( extensionUpdateCount > 0)
                offset = (totalRecords - extensionUpdateCount);
            indexProcessFor = getProcessOrIndexName(refsetId, true);
            LuceneUtility.getIndexWriter(getProcessOrIndexName(refsetId, false));

            //Changes for Transclosure
            if( DBSchemaMapping.TRANSCLOSURE.equalsIgnoreCase(refsetId) && moduleIdSet != null ) {
                //Start index from scratch
                offset = 0;
                //To display correct number of index,i.e,all
                extensionUpdateCount = (int) totalRecords;
            }

            //Display the total no. of records needed to be indexed
            isExtensionSelected = displayTotalIndexGetIsExtensionSelected( moduleIdSet, refsetId, extensionUpdateCount, totalRecords );

            //Changes for Transclosure
            if( DBSchemaMapping.TRANSCLOSURE.equalsIgnoreCase(refsetId) && isExtensionSelected ) {
                //for modifyDBquery() and retrieveColumns()
                isExtensionSelected = false;
                //Deleting TC index
                logger.info(LoggerUtility.ConsoleWithLog, "Deleting old TC index ...");
                LuceneUtility.indexWriter.deleteAll();
                LuceneUtility.getIndexWriter(refsetId).commit();
            }

            //Index Creation Begins
			domainUtil.setOffset(offset);
			domainUtil.setNumberOfRecords(indexOffset);
			logger.info(LoggerUtility.ConsoleWithLog,
				 "{} indexes are going to generate ... Please wait while index generation completes ...",indexProcessFor);

			if (totalRecords > 0) {
				do {
					logger.info(LoggerUtility.ConsoleWithLog, "{}{} / {}",NUMBER_OF_RECORDS_WHICH_ARE_INDEXED_TILL_NOW , offset , totalRecords);
					if (DBSchemaMapping.SIMPLEMAP.equalsIgnoreCase(refsetId)
							|| DBSchemaMapping.DESCRIPTION.equalsIgnoreCase(refsetId)
							|| DBSchemaMapping.TEXTDEFINITION.equalsIgnoreCase(refsetId)
							|| DBSchemaMapping.RELATIONSHIP.equalsIgnoreCase(refsetId)
							|| DBSchemaMapping.CONCRETE_RELATIONSHIP.equalsIgnoreCase(refsetId)
							|| DBSchemaMapping.IDENTIFIER.equalsIgnoreCase(refsetId)
							|| DBSchemaMapping.TRANSCLOSURE.equalsIgnoreCase(refsetId)) {
						this.addLuceneDocument(domainUtil.getDomain(refsetId, offset, indexOffset,isExtensionSelected));
						}
					else if (DBSchemaMapping.REFSET.equalsIgnoreCase(refsetId) || DBSchemaMapping.cREFSET.equalsIgnoreCase(refsetId)) {
						this.addRefsetLuceneDocument(
								domainUtil.getDomaincRefset(getProcessOrIndexName(refsetId, true), offset, indexOffset, moduleIdSet));
					} else
						this.addRefsetLuceneDocument(domainUtil.getDomainRefset(refsetId, offset, totalRecords));
					offset = offset + indexOffset;
					domainUtil.setOffset(offset);
					domainUtil.setNumberOfRecords(indexOffset);
				} while (totalRecords > offset);
				if (offset > totalRecords) {
					logger.info(LoggerUtility.ConsoleWithLog, "{}{} / {}",
							NUMBER_OF_RECORDS_WHICH_ARE_INDEXED_TILL_NOW , totalRecords , totalRecords);
				} else {
					logger.info(LoggerUtility.ConsoleWithLog, "{}{}",indexProcessFor , INDEX_GENERATION_PROCESS_INTERRUPTED);
					return false;
				}
			}
			if (DBSchemaMapping.DESCRIPTION.equalsIgnoreCase(refsetId))
				DESCRIPTION_ALL_RECORDS = (int) totalRecords;
			else if (DBSchemaMapping.RELATIONSHIP.equalsIgnoreCase(refsetId))
				RELATIONSHIP_ALL_RECORDS = (int) totalRecords;
			else if (DBSchemaMapping.CONCRETE_RELATIONSHIP.equalsIgnoreCase(refsetId))
				CONCRETE_RELATIONSHIP_ALL_RECORDS = (int) totalRecords;
			else if (DBSchemaMapping.TRANSCLOSURE.equalsIgnoreCase(refsetId))
				RELATIONSHIP_TC_ALL_RECORDS = (int) totalRecords;
			else if (DBSchemaMapping.IDENTIFIER.equalsIgnoreCase(refsetId))
				IDENTIFIER_RECORDS_COUNT = (int) totalRecords;
			LuceneUtility.getIndexWriter(refsetId).commit();
		} finally {
			updateOffset(); // reset offset value after index generation
			LuceneUtility.getIndexWriter(refsetId).close();
			this.releaseLuceneResources();
		}
		logger.info(LoggerUtility.ConsoleWithLog, "{}{}", indexProcessFor , INDEX_GENERATION_PROCESS_COMPLETED);
		return true;
	}

	/**
	 * The method reset the offset value if international DB is being updated
	 *
	 * @return void
	 *
	 **/
	private void updateOffset() {
		// the block reset the offset value
		DBSchemaMapping.DESCRIPTION_TEXTDEFINITION_CURRENTID = "0";
		DBSchemaMapping.RELATIONSHIP_CURRENTID = "0";
		DBSchemaMapping.CONCRETE_RELATIONSHIP_CURRENTID = "0";
		DBSchemaMapping.TRANSCLOSURE_CURRENTID = "0";
	}

	private boolean checkIsExtension(String indexProcessFor) {
		boolean checkFlag = false;
		if(indexProcessFor.equalsIgnoreCase("Refset"))
			checkFlag = true;
		return checkFlag;
	}

	/**
     * Checks whether the given (index) directory exists.
	 *
	 * @param indexDirectory
	 * @return boolean value true/false
	 */
	private boolean checkDirectory(String indexDirectory) {
        boolean dirCheck = true;
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		PropertyReader.loadSystemProperties();
		String dataDir = PropertyReader.getProperty(DATA_DIR);
		if (dataDir != null && !dataDir.isEmpty()) {
			dataDir = dataDir + File.separator + indexDirectory;
			File indexDir = new File(dataDir);
			if (!indexDir.exists()) {
                dirCheck = false;
                logger.info(LoggerUtility.CONSOLE, "{} directory is not present", indexDirectory);
            } else if (!indexDir.isDirectory()) {
                dirCheck = false;
                logger.info(LoggerUtility.CONSOLE, "{} is not a directory", indexDirectory);
            }
		}
        return dirCheck;
    }


	private boolean createRelationTypesIndex() throws IOException, java.text.ParseException {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		List<String> indexedrelation = new ArrayList<>();

		IndexWriter indexWriter = null;
        if (checkDirectory(REL_TYPE_INDEX)) {
            try {
                indexedrelation = lookupAgent.getRelationType();
                if (indexedrelation != null && relationTypesForIndexing != null) {
                    relationTypesForIndexing.removeAll(indexedrelation);
                    for (String i : indexedrelation)
                        LuceneUtility.relationTypeMap.values().remove(i);
                }

            } catch (ParseException | IOException e) {
                // Log the Exception
                logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
            }
        }

		boolean flag = false;
        ExploreIndex exploreAgent = new ExploreIndex();
		Set<Concept> descAttribute = exploreAgent.searchTC(EnumRelationshipType.ATTRIBUTE.getId());
		for (Concept c : descAttribute) {
			String fsn = c.getFullySpecifiedName().toLowerCase();
			if (fsn.contains(")") && fsn.contains("(")) {
				int i = fsn.indexOf("(") - 1;
				fsn = fsn.substring(0, i);
			}
			if (!indexedrelation.contains(fsn)) {
				LuceneUtility.relationTypeMap.put(c.getId(), fsn);
				relationTypesForIndexing.add(fsn);
			}
		}
		if (!relationTypesForIndexing.isEmpty() && !LuceneUtility.relationTypeMap.isEmpty()) {
			String indexDirectory = REL_TYPE_INDEX;
			try {
				indexWriter = LuceneUtility.getIndexWriter(indexDirectory);
				Document document = null;
				for (Map.Entry<String, String> entry : LuceneUtility.relationTypeMap.entrySet()) {
					String term = entry.getValue();
					term = term.trim();
					document = new Document();
					document.add(new StringField(RELATION_TYPE, term, Field.Store.YES));
					document.add(new StringField(CONCEPTID, entry.getKey(), Field.Store.YES));
					document.add(new StringField(RELATION_TYPE_ALL, RELATION_TYPE_ALL, Field.Store.YES));
					indexWriter.addDocument(document);
				}
				flag = true;
				LookupService.updateRelationType = true;
			} finally {
				if (indexWriter != null) {
					indexWriter.commit();
					indexWriter.close();
				}
				this.releaseLuceneResources();
			}
		} else {
			flag = true;
		}
		return flag;

	}

	/**
	 * Creating semantic tags based on provided SNOMED CT RF2 at time of index
	 * creation
	 *
	 * @param indexDirectory
	 * @param semanticTags
	 * @return boolean value true/false
	 * @throws IOException
	 */
	private boolean createSemanticTagsIndex() throws IOException {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		// identify and remove duplicate semantic tags before indexing
		Set<String> indexedSemanticTags = new HashSet<>();
		IndexWriter indexWriter = null;
        if (checkDirectory(SEMINDEX)) {
            try {
                indexedSemanticTags = lookupAgent.getSemanticTags();
                if (!indexedSemanticTags.isEmpty() && (!semanticTagsForIndexing.isEmpty()))
                    semanticTagsForIndexing.removeAll(indexedSemanticTags);
            } catch (ParseException | IOException e) {
                // Log the Exception
                logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
            }
        }

		boolean flag = false;
		// adding semantic tags to index directory
		if (!semanticTagsForIndexing.isEmpty()) {

			this.removeInvalidSemanticTags(semanticTagsForIndexing);
			String indexDirectory = SEMINDEX;
			try {
				indexWriter = LuceneUtility.getIndexWriter(indexDirectory);
				Document document = null;
				for (String semanticTag : semanticTagsForIndexing) {
					semanticTag = semanticTag.trim();
					document = new Document();
					document.add(new StringField(HIERARCHY, semanticTag, Field.Store.YES));
					document.add(new StringField(SEMANTIC_TAG, SEMANTIC_TAG, Field.Store.YES));
					indexWriter.addDocument(document);
				}
				flag = true;
				LookupService.updateSematicTag = true;
			} finally {
				if (indexWriter != null) {
					indexWriter.commit();
					indexWriter.close();
				}
				this.releaseLuceneResources();
			}
		} else {
			flag = true;
		}
		return flag;
	}

	/**
	 * removeInvalidSemanticTags method will be used for removing irrelevant/ not
	 * properly defined semantic tags
	 *
	 * @param semanticTagsForIndexing
	 * @return Set of {@link String} having semantic tags init for indexing.
	 */
	private Set<String> removeInvalidSemanticTags(Set<String> semanticTagsForIndexing) {
		Set<String> semanticTagsForRemove = new HashSet<>();
		String[] specialCharacters = { "&", ":", "[", "]", "(", ")", "+", "-", ",", "!" };
		boolean discardSemanticTag = false;
		String[] semArray = null;
		for (String semanticTag : semanticTagsForIndexing) {
			discardSemanticTag = false;
			if (!semanticTag.equalsIgnoreCase("snomed rt+ctv3"))
				for (int i = 0; i < specialCharacters.length; i++) {
					if (semanticTag.contains(specialCharacters[i])) {
						discardSemanticTag = true;
						break;
					}
				}
			if (discardSemanticTag)
				semanticTagsForRemove.add(semanticTag);
			else if (!semanticTag.equalsIgnoreCase("snomed rt+ctv3")) {
				/*
				 * check semantic tag for nos word init ex. pneumonitis, allergic nos, ca
				 * ovary/uterine adnexa nos
				 */
				semArray = semanticTag.split(" ");
				for (String word : semArray) {
					if (word.equalsIgnoreCase("nos")) {
						semanticTagsForRemove.add(semanticTag);
						break;
					}
				}
			}

		}
		semanticTagsForIndexing.removeAll(semanticTagsForRemove);

		return semanticTagsForIndexing;
	}

	/**
	 * This method is use to index distinct refsetid with respective name
	 *
	 * @param refsetIdList contains refsetid , refset term
	 * @param refsetId
	 */
	private void addDistinctRefsetForIndexing(HashMap<String, String> refsetIdList, String refsetId) {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		Connection connection = null;
		Statement statement = null;

		try {
			Document document = null;
			LuceneUtility.getIndexWriter(refsetId);
			connection = ConnectionManager.getConnection();
			statement = connection.createStatement();
			if (refsetIdList != null) {
				long refsetcount = 0;
				for (String refset : refsetIdList.keySet()) {
					refsetcount = DBUtil.getTotalRefsetCount(refset, statement);
					document = new Document();
					document.add(new StringField(DBSchemaMapping.REFSET_ID, refset, Field.Store.YES));
					document.add(new StringField(REFSETTERM, refsetIdList.get(refset), Field.Store.YES));
					document.add(new StringField(DISTINCT, "1", Field.Store.YES));
					document.add(new StringField(REFSETCOUNT, String.valueOf(refsetcount), Field.Store.YES));
					LuceneUtility.indexWriter.addDocument(document);
				}

			} else {
				long refsetcount = DBUtil.getTotalRefsetCount(refsetId, statement);
				document = new Document();
				document.add(new StringField(DBSchemaMapping.REFSET_ID, refsetId, Field.Store.YES));
				document.add(new StringField(REFSETTERM, "", Field.Store.YES));
				document.add(new StringField(DISTINCT, "1", Field.Store.YES));
				document.add(new StringField(REFSETCOUNT, String.valueOf(refsetcount), Field.Store.YES));
				LuceneUtility.indexWriter.addDocument(document);
			}

			LuceneUtility.getIndexWriter(refsetId).commit();
			LuceneUtility.getIndexWriter(refsetId).close();

		} catch (IOException | SQLException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		} finally {
			try {
				this.releaseLuceneResources();
				if (statement != null)
					DBUtil.closeStatement(statement);
				if (connection != null)
					connection.close();
			} catch (SQLException e) {
				logger.error(LoggerUtility.Exception, STATEMENT_IS_NOT_CLOSED);
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}

		}
	}

	/**
	 * This method is used to delete old extension documents.
     * Helpful when index is recreated for an extension.
	 *
	 * @param moduleId
	 * 					Module Identifier .
	 */
	private void deleteOldExtensionDocument( String moduleId ) {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
        try {
            LuceneUtility.getIndexWriter(REFINDEX);
            BooleanQuery.Builder builder = new BooleanQuery.Builder();
            //Queries
            Query distinctQuery = new TermQuery(new Term( DISTINCT, "2"));
            Query idQuery = new TermQuery(new Term( DBSchemaMapping.DESCRIPTION_CONCEPT_ID, moduleId));
            //Add Queries (AND)
            builder.add(distinctQuery, BooleanClause.Occur.MUST);
            builder.add(idQuery, BooleanClause.Occur.MUST);
            //Delete if already exist
            LuceneUtility.indexWriter.deleteDocuments( builder.build() );
		} catch (IOException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		} finally {
            try {
                LuceneUtility.getIndexWriter(REFINDEX).commit();
                LuceneUtility.getIndexWriter(REFINDEX).close();
                this.releaseLuceneResources();
            } catch (IOException e) {
                logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
            }
		}
	}

	/**
	 * This method is use to index distinct refsetid with respective name
	 *
	 * @param refsetIdList contains refsetid , refset term
	 * @param refsetId
	 */
	public void addExtensionDetailsForIndexing(Set<String> moduleIdSet) {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		Connection connection = null;
		Statement statement = null;
        long extensionCount = 0;
        HashMap<String,String>refsetIdListCheck=new HashMap<>();
		try {
			Document document = null;
			connection = ConnectionManager.getConnection();
			statement = connection.createStatement();
            if (moduleIdSet != null && !moduleIdSet.isEmpty()) {
                for (String moduleId : moduleIdSet) {
                    if (!INDIA_MODULE_ID.equalsIgnoreCase(moduleId))
                        refsetIdListCheck = DBUtil.getDistinctRefsetId(moduleId, null, statement);
                    if(!INDIA_MODULE_ID.equalsIgnoreCase(moduleId) && refsetIdListCheck.isEmpty()) {
                        //Delete previously created document
                        deleteOldExtensionDocument( moduleId );
                        //Getting indexWriter
                        LuceneUtility.getIndexWriter(REFINDEX);
                        extensionCount = DBUtil.getTotalExtensionCount(moduleId,statement);
                        //Create new document
                        document = new Document();
                        document.add(new StringField(DBSchemaMapping.DESCRIPTION_CONCEPT_ID, moduleId, Field.Store.YES));
                        document.add(new StringField("ExtensionFSN", DBUtil.getConceptFSN(moduleId,statement), Field.Store.YES));
                        document.add(new StringField(DISTINCT, "2", Field.Store.YES));
                        document.add(new StringField("ExtensionCount", String.valueOf(extensionCount), Field.Store.YES));
                        LuceneUtility.indexWriter.addDocument(document);
                        //Saving index
                        LuceneUtility.getIndexWriter(REFINDEX).commit();
                        LuceneUtility.getIndexWriter(REFINDEX).close();
                    }
                }
            }
		} catch (IOException | SQLException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		} finally {
			try {
				this.releaseLuceneResources();
				if (statement != null)
					DBUtil.closeStatement(statement);
				if (connection != null)
					connection.close();
			} catch (SQLException e) {
				logger.error(LoggerUtility.Exception, STATEMENT_IS_NOT_CLOSED);
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}

		}
	}

	/**
	 * For Deleting the old created index of refset.
	 *
	 * @param refsetId    Identifier of Refset
	 * @param indexWriter
	 */
	private void deleteRefsetDocument(final String refsetId) throws IOException {
		try {
			Query query1 = new WildcardQuery(new Term(DBSchemaMapping.REFSET_ID, refsetId));
			LuceneUtility.indexWriter = LuceneUtility.getIndexWriter(refsetId);
			LuceneUtility.indexWriter.deleteDocuments(query1);
		} finally {
			LuceneUtility.getIndexWriter(refsetId).commit();
			LuceneUtility.getIndexWriter(refsetId).close();
			this.releaseLuceneResources();
		}
	}

	/**
	 * Adds documents to lucene index.
	 *
	 * @param List of {@link CompositeDescription}, {@link Refset}}
	 * @return {@link IndexWriter}.
	 * @throws Exception
	 */
	private IndexWriter addRefsetLuceneDocument(List<CompositeDescription> list) throws Exception {
		Logger logger = LogManager.getLogger(IndexCreationDeletion.class);
		if (list != null) {
			Document document = null;
			if (!list.isEmpty()) {
				Field id = new StringField(ID, "", Field.Store.YES);
				Field active = new StringField(ACTIVE, "", Field.Store.YES);
				Field conceptId = new StringField(CONCEPTID, "", Field.Store.YES);
				Field typeId = new StringField(TYPEID, "", Field.Store.YES);
				Field term = new TextField(TERM, "", Field.Store.YES);
				Field hierarchy = new StringField(HIERARCHY, "", Field.Store.YES);
				Field preferredTerm = new StringField(IS_PREFERRED_TERM, "", Field.Store.YES);
				Field conceptState = new StringField(CONCEPT_STATE, "", Field.Store.YES);
				Field conceptFSN = new StringField(CONCEPT_FSN, "", Field.Store.YES);
				Field definitionStatus = new StringField(DEFINITIONSTATUS, "", Field.Store.YES);
				Field moduleId = new StringField(DESCRIPTION_MODID, "", Field.Store.YES);
				Field caseSignificanceId = new StringField(DBSchemaMapping.DESCRIPTION_CASE_SIGNIFICANCE_ID, "",
						Field.Store.YES);
				Field languageCode = new StringField(DBSchemaMapping.DESCRIPTION_LANGUAGE_CODE, "", Field.Store.YES);
				Field descriptionEffectiveTime = new StringField(DBSchemaMapping.DESCRIPTION_EFFECTIVE_TIME, "",
						Field.Store.YES);
				Field refsetLangReferenceComponentId = new StringField(
						DBSchemaMapping.REFSETLANG_REFERENCED_COMPONENT_ID, "", Field.Store.YES);
				Field refsetLangReferenceId = new StringField(DBSchemaMapping.REFSETLANG_REFSET_ID, "",
						Field.Store.YES);
				Field refsetLangActive = new StringField(DBSchemaMapping.REFSETLANG_ACTIVE, "", Field.Store.YES);
				Field refsetLangAcceptability = new StringField(DBSchemaMapping.REFSETLANG_ACCEPTABILITY_ID, "",
						Field.Store.YES);
				Field refsetReferenceId = new StringField(DBSchemaMapping.REFSET_ID, "", Field.Store.YES);
				Field refsetModuleId = new StringField(DBSchemaMapping.REFSET_MODULE_ID, "", Field.Store.YES);
				Field refsetTargetId = new StringField(DBSchemaMapping.cREFSET_TARGETID, "", Field.Store.YES);
				Field refsetActive = new StringField(DBSchemaMapping.REFSET_ACTIVE, "", Field.Store.YES);

				for (CompositeDescription compositeDescription : list) {
					/* create document to index */

					/*
					 * Create fields to be indexed for document As term need be indexed and to be
					 * shown in results , so use it as a text field. Add fields to document
					 */
					try {
						document = new Document();
						id.setStringValue(compositeDescription.getId());
						document.add(id);
						active.setStringValue(compositeDescription.getActiveStatus() + "");
						document.add(active);
						conceptId.setStringValue(compositeDescription.getConceptId());
						document.add(conceptId);
						typeId.setStringValue(compositeDescription.getType());
						document.add(typeId);
						//Added space for better search
						//Removed in retrieval
						term.setStringValue(compositeDescription.getTerm().replace("(", "( "));
						document.add(term);
						hierarchy.setStringValue(compositeDescription.getHierarchy());
						document.add(hierarchy);
						preferredTerm.setStringValue(compositeDescription.getIsPreferredTerm());
						document.add(preferredTerm);
						conceptState.setStringValue(compositeDescription.getConceptState());
						document.add(conceptState);
						conceptFSN.setStringValue(compositeDescription.getConceptFsn());
						document.add(conceptFSN);
						definitionStatus.setStringValue(compositeDescription.getDefinitionStatus());
						document.add(definitionStatus);
						moduleId.setStringValue(compositeDescription.getModuleId());
						document.add(moduleId);
						caseSignificanceId.setStringValue(compositeDescription.getCaseSId());
						document.add(caseSignificanceId);
						languageCode.setStringValue(compositeDescription.getLangCode());
						document.add(languageCode);
						descriptionEffectiveTime.setStringValue(compositeDescription.getTime() + "");
						document.add(descriptionEffectiveTime);

						if (compositeDescription.getRefSetLangMember() != null) {
							refsetLangReferenceComponentId.setStringValue(
									compositeDescription.getRefSetLangMember().getReferencedComponentId());
							document.add(refsetLangReferenceComponentId);
							refsetLangReferenceId
									.setStringValue(compositeDescription.getRefSetLangMember().getRefSetId());
							document.add(refsetLangReferenceId);
							refsetLangActive
									.setStringValue(compositeDescription.getRefSetLangMember().getActiveStatus() + "");
							document.add(refsetLangActive);
							refsetLangAcceptability
									.setStringValue(compositeDescription.getRefSetLangMember().getAcceptabilityId());
							document.add(refsetLangAcceptability);
						}

						refsetReferenceId.setStringValue(compositeDescription.getRefset().getRefSetId());
						document.add(refsetReferenceId);
						refsetModuleId.setStringValue(compositeDescription.getRefset().getModuleId());
						document.add(refsetModuleId);
						refsetActive
								.setStringValue(Integer.toString(compositeDescription.getRefset().getResetActive()));
						document.add(refsetActive);
						if (compositeDescription.getRefset().getTargetId() != null) {
							refsetTargetId.setStringValue(compositeDescription.getRefset().getTargetId());
							document.add(refsetTargetId);
						}
						LuceneUtility.indexWriter.addDocument(document);
						// adding semantic tags into Set for storing index
						if (!compositeDescription.getHierarchy().isEmpty())
							semanticTagsForIndexing.add(compositeDescription.getHierarchy());
					} catch (Exception e) {
						if (compositeDescription.getConceptId() != null && compositeDescription.getId() != null) {
							String msg = "";
							if (e.getMessage() != null)
								msg = e.getMessage() + ", ";
							msg = msg + "conceptId: " + compositeDescription.getConceptId() + " , descriptionId: "
									+ compositeDescription.getId() + " , refset id : "
									+ compositeDescription.getRefset().getRefSetId();
							logger.error(LoggerUtility.ConsoleWithException, "{}", msg);
							throw new IndexException(msg);
						} else
							throw new Exception(e);
					}
				}
			}
		}
		return LuceneUtility.indexWriter;
	}


}
