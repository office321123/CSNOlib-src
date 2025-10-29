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
package in.cdac.medinfo.csnotk.csnolib.service;

import java.io.Serializable;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import in.cdac.medinfo.csnotk.csnolib.luceneindexutils.SearchIndex;
import in.cdac.medinfo.csnotk.csnolib.luceneindexutils.LookupIndex;
import in.cdac.medinfo.csnotk.csnolib.commons.ConceptDetails;
import in.cdac.medinfo.csnotk.csnolib.commons.Constants;
import in.cdac.medinfo.csnotk.csnolib.commons.DBSchemaMapping;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumComponent;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumDirection;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumLangRefset;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumRelationshipType;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumSemanticTag;
import in.cdac.medinfo.csnotk.csnolib.model.ComponentFactory;
import in.cdac.medinfo.csnotk.csnolib.model.CompositeDescription;
import in.cdac.medinfo.csnotk.csnolib.model.Concept;
import in.cdac.medinfo.csnotk.csnolib.model.Relationship;
import in.cdac.medinfo.csnotk.csnolib.model.Identifier;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;


/**
 * Provides the basic methods to query the SNOMED CT repository for finding
 * {@link Concept} details based on {@link Concept} ID, Relationships etc.
 */
public class LookupService implements Serializable{
	private static final long serialVersionUID = 1L;
	private static final String RANGE= "[0-9]*";
	private static final String SNOMED_RT = "snomed rt";
	public static boolean updateSematicTag=false;
	public static boolean updateRelationType=false;
	private static Set<String> semanticTagSet=new HashSet<>();
	private static List<String> relationTypeSet=new ArrayList<>();
	private SearchIndex searchAgent = new SearchIndex();
	private LookupIndex lookupAgent = new LookupIndex();

	/**
	 * Returns the list of descriptions including Fully specified names (FSN).
	 * @param conceptId SNOMED CT concept identifier.
	 * @param enumLangRefset {@link EnumLangRefset} Specifies English language reference set for US or UK.
	 * @return List of {@link CompositeDescription} for given concept id.
	 */
	public List<CompositeDescription> getAllDescriptions(String conceptId,EnumLangRefset enumLangRefset){
		Logger logger = LogManager.getLogger(LookupService.class);
		if (null == conceptId || !conceptId.matches(RANGE))
			return Collections.emptyList();
		else {
			PropertyReader.loadSystemProperties();
			HashMap<String, List<String>> queryParams = new HashMap<>();
			queryParams.put(Constants.SEARCH_TERM, Arrays.asList(conceptId));
			queryParams.put(Constants.MAX_RECORDS,Arrays.asList(PropertyReader.getProperty(Constants.SEARCH_RETURNLIMIT)));
			queryParams.put(DBSchemaMapping.REFSETLANG_REFSET_ID ,Arrays.asList(enumLangRefset.getValue()));
			List<CompositeDescription> output = new ArrayList<>();
			try {
				output.addAll(searchAgent.search(queryParams,true));
			} catch (Exception e) {
				// Log the Exception
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
			return output;
		}
	}

	/**
	 * Searches given concept id in the SNOMED CT repository based on provided relationship type, direction.
	 * @param
	 *  conceptId - {@link String} Concept ID to be searched in SNOMED CT repository.<br>
	 * 	@param enumRelationshipType - {@link EnumRelationshipType} Type of relationship.<br>
	 *            If enumRelationshipType is,<br>
	 *  		  is a - It will return only "is a" relation type Components.<br>
	 * 			  all - It will return only "all" relation type Components.<br>
	 * 			  finding site - It will return only "finding site" relation type Components.<br>
	 *  @param direction - {@link EnumDirection} Relationship direction i.e whether the specified concept Id is the source or destination
	 * 				Possible values for directions is,<br>
	 * 				source - concept id is a source<br>
	 * 				destination - concept id is a destination
	 *  @return Set of {@link Concept} matching the given parameter.<br>
	 */
	//created for lucene to get related concepts for lucene indexes

	public Set<Concept> getRelations(String conceptId,String relationshipType, EnumDirection direction)
	{
		Logger logger = LogManager.getLogger(LookupService.class);
		PropertyReader.loadSystemProperties();
		List<Relationship> lstrelationships = null;
		Set<Concept> relConcepts=new HashSet<>();
		relationTypeSet =getRelationShipType();
		if(relationTypeSet.contains(relationshipType.trim().toLowerCase()) || relationshipType.toLowerCase().equals(EnumRelationshipType.ALL.getValue())||relationshipType.toLowerCase().equals(EnumRelationshipType.IS_A.getValue())) {
			try
			{
				if(direction==(EnumDirection.DESTINATION)){
					lstrelationships =lookupAgent.getRelationships(conceptId, relationshipType, direction);
					for (Relationship rel : lstrelationships) {
						relConcepts.add(rel.getSourceConcept());
					}
				}
				else if(direction==EnumDirection.SOURCE){
					lstrelationships =lookupAgent.getRelationships(conceptId, relationshipType, direction);
					for (Relationship rel : lstrelationships) {
						relConcepts.add(rel.getDestinationConcept());
					}
				}
			}
			catch (Exception e){
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			}
			return relConcepts;
		}
		else {
			logger.error(LoggerUtility.Exception, "Invalid relationship type : {}",relationshipType);
			return Collections.emptySet();
		}
	}


	/**
	 * Returns concept details associated for a given concept identifier (corresponding descriptions and relationships are also listed)
	 * @param id {@link String} identifier of the SNOMED CT {@link Concept}.
	 * @param enumLangRefsetId {@link EnumLangRefset} Specifies English language reference set for US or UK.	 *
	 * @return {@link ConceptDetails} that contains the details corresponding to a particular SNOMED CT Concept
	 * (including descriptions and relationships related to that particular concept).
	 */

	public ConceptDetails getConceptDetails(String id,EnumLangRefset enumLangRefsetId) {
		Logger logger = LogManager.getLogger(LookupService.class);
		if (null == id || !id.matches(RANGE))
			return null;

		ConceptDetails conceptDetails=null;
		Concept concept =null;
		List<CompositeDescription> descriptions=null;
		List<Relationship> relationships=new ArrayList<>();
		List<Identifier> identifiers=null;
		try{
			descriptions = new ArrayList<>(this.getAllDescriptions(id,enumLangRefsetId));
			relationships=lookupAgent.getRelationships(id,"all",EnumDirection.getEnum("source"));
			identifiers = searchAgent.searchAlternateIdentifiers(id,null);
			boolean active=false;
			if(relationships.isEmpty())
				concept=searchAgent.search(id);
			else if(relationships.get(0)!=null)
				concept=relationships.get(0).getSourceConcept();
			if(concept!=null && 1==concept.getActiveStatus())
				active=true;
			if(null == concept)
				return null;
			else
				conceptDetails = new ConceptDetails(descriptions,relationships,identifiers,concept.getFullySpecifiedName(),id,concept.getDefinitionStatusId(), active,
						concept.getTime(), concept.getModuleId());
		}
		catch(Exception e){
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return conceptDetails;
	}


	/**
	 *  Returns all concept associated for a given attribute name
	 * @param attributeName
	 * @return  {@link Concept} that contains the list of corresponding to a particular SNOMED CT Concept attribute name and attribute value
	 */

	public List<Relationship> getConcepts(String attribute){
		return this.getConcepts(attribute, null, null, false, null, false);
	}

	/**
	 * Returns all concept associated for a given attribute name and semantic tags
	 * @param attributeName
	 * @param semanticTagList
	 * @return  {@link Concept} that contains the list of corresponding to a particular SNOMED CT Concept attribute name
	 */

	public List<Relationship> getConcepts(String attribute,List<String> semanticTagList){
		return this.getConcepts(attribute,semanticTagList,null,false,null,false);
	}

	/**
	 * Returns all concept associated for a given attribute name and destination id (attribute value)
	 * @param attributeName
	 * @param destinationId
	 * @return  {@link Concept} that contains the list of corresponding to a particular SNOMED CT Concept attribute name and attribute value
	 */

	public List<Relationship> getConcepts(String attribute,String destinationId){
		return this.getConcepts(attribute,null,destinationId,false,null,false);
	}

	/**
	 * Returns all concept associated for a given attribute name, semantic tags and destination id (attribute value)
	 * @param attributeName
	 * @param semanticTagList
	 * @param destinationId
	 * @return  {@link Concept} that contains the list of corresponding to a particular SNOMED CT Concept attribute name and attribute value
	 */

	public List<Relationship> getConcepts(String attribute,List<String> semanticTagList,String destinationId){
		return this.getConcepts(attribute,semanticTagList,destinationId,false,null,false);
	}

	/**
	 *  Returns all concept associated for a given attribute name and other parameters
	 * @param attributeName
	 * @param semanticTagList
	 * @param destinationId
	 * @param subsumption
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @param excludeConcept
	 * @return  {@link Relationship} that contains the list of Relationships corresponding to a particular SNOMED CT attribute value
	 */

	public List<Relationship> getConcepts(String attribute, List<String> semanticTagList, String destinationId,
			boolean subsumption,List<String> parentIdList,boolean excludeConcept){
		Logger logger = LogManager.getLogger(LookupService.class);
		HashMap<String, List<String>> queryParam = null;
		List<Relationship> resultList = null;
		PropertyReader.loadSystemProperties();
		relationTypeSet=getRelationShipType();

		try {
			if(attribute!=null){
				//initialization if and only if satisfies criteria
				queryParam = new HashMap<>();
				attribute=attribute.trim().toLowerCase();
				if(attribute.isEmpty())
					throw new IllegalArgumentException("Attribute type can't be empty");
				else if(!attribute.matches("^[A-Za-z\\s\\-]*$"))
					throw new IllegalArgumentException("Invalid attribute type: "+attribute);
				else if(!relationTypeSet.contains(attribute.trim().toLowerCase()) && !attribute.toLowerCase().equals(EnumRelationshipType.IS_A.getValue())) //null==EnumRelationshipType.getEnumForValue(attribute))
					throw new IllegalArgumentException("Invalid attribute type: "+attribute);
				else
					queryParam.put(Constants.TYPE+Constants.CONCEPTID, Arrays.asList(attribute));
			}else
				throw new IllegalArgumentException("Attribute type can't be null");

			if(null != semanticTagList){
				//remove empty elements and convert others to lowercase
				Iterator<String> semanticTagIterator = semanticTagList.iterator();
				while (semanticTagIterator.hasNext()){
					if(semanticTagIterator.next().isEmpty())
						semanticTagIterator.remove();
					else
						semanticTagIterator.toString().trim().toLowerCase();
				}
				//get indexed semantic tag from sem index dir
				semanticTagSet=this.getSemanticTags();

				//replace snomed rt ctv3 to snomed rt+ctv3
				if(semanticTagList.contains(SNOMED_RT) && semanticTagList.contains("ctv3")){
					semanticTagList.remove(SNOMED_RT);
					semanticTagList.remove("ctv3");
					semanticTagList.add("snomed rt+ctv3");
				}
				//validate semantic tags
				if(!semanticTagSet.containsAll(semanticTagList)){
					//identify wrong semantic tag
					for(String semanticTag:semanticTagList){
						if(!semanticTagSet.contains(semanticTag)){
							if(!semanticTag.equalsIgnoreCase(EnumSemanticTag.ALL.getValue()))
								throw new IllegalArgumentException("Invalid semantic tag: "+semanticTag);
						}
					}

				}
				queryParam.put(Constants.SEMANTIC_TAG, semanticTagList);
			}

			if(destinationId!=null){
				if(destinationId.isEmpty())
					throw new IllegalArgumentException("ERROR:Destination id can't be empty");
				else if(!destinationId.matches("^[\\d]*$") || destinationId.length()>16 || destinationId.charAt(destinationId.length()-2)!='0')
					throw new IllegalArgumentException("ERROR:Invalid Destination id");
				else {
					//For destinationId
					queryParam.put(Constants.DESTINATION+Constants.CONCEPTID, Arrays.asList(destinationId));
					resultList = lookupAgent.getConcepts(queryParam);
					if(subsumption) {
						ExploreService exploreService = new ExploreService();
						//For Children
						Set<Concept> allDescendantsSet = exploreService.getAllDescendantConcepts(destinationId);
						if( allDescendantsSet.size() > 0 ) {
							for (Concept cpt : allDescendantsSet) {
								queryParam.put(Constants.DESTINATION+Constants.CONCEPTID, Arrays.asList(cpt.getId()));
								resultList.addAll(lookupAgent.getConcepts(queryParam));
							}
						}
					}
				}
			}

			//Parent Id processing
			if(parentIdList!=null && !parentIdList.isEmpty()) {
				resultList=processForParentIdSearchForRelationship(resultList, parentIdList, excludeConcept);
			}


			return resultList;
		}catch (ParseException | IOException | IllegalArgumentException e){
			//Log the Exception
			if(e instanceof IllegalArgumentException)
				logger.info(LoggerUtility.CONSOLE, "Error: {}",e.getMessage());
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}catch (Exception e){
			//Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return Collections.emptyList();
	}




	/**
	 * Returns a SNOMED CT {@link Concept} associated for a given {@link Concept} identifier.
	 * @param id {@link String} identifier of the SNOMED CT {@link Concept}.
	 * @return {@link Concept} SNOMED CT concept.
	 */

	public Concept getConcept(String id) {
		if (null == id || !id.matches(RANGE))
			return null;
		ComponentFactory componentFactory = ComponentFactory.getInstance();
		Concept concept = null;
		concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, id);
		return concept;
	}


	/**
	 * Returns {@link List} of SNOMED CT {@link Concept} associated for a given {@link Concept} identifier.
	 * @param ids {@link List} {@link String} identifier of the SNOMED CT {@link Concept}.
	 * @return {@link List} {@link Concept} SNOMED CT concept
	 */

	public List<Concept> getConcept(List<String> ids) {
		List<Concept> concepts= new ArrayList<>();
		if (null == ids)
			return Collections.emptyList();
		for (String id : ids) {
			ComponentFactory componentFactory = ComponentFactory.getInstance();
			Concept concept = null;
			concept = (Concept) componentFactory.getComponent(EnumComponent.CONCEPT, id);
			concepts.add(concept);
		}
		return concepts;
	}


	/**
	 * The method will return List of Relationships with respect to parent(s).
	 * @param searchResultRelationship LinkedHashSet of {@link Relationship} Relationships.
	 * @param parentIdList List of Identifier of Concepts if search is to be done from it's descendants only and null if search is to be done from whole SNOMED CT Terminology.
	 * @param excludeConcept {boolean true/false} true= searching the relationship other than respective parent id ; false = searching the relationships within a respective parent id
	 * @return List of {@link Relationship}
	 */
	private List<Relationship> processForParentIdSearchForRelationship(List<Relationship> searchResultRelationship, List<String> parentIdList,boolean excludeConcept)
	{
		ExploreService exploreService = new ExploreService();
		if(parentIdList!=null && !parentIdList.isEmpty())
		{
			Set<Concept> allDescendantsSet = new LinkedHashSet<>();
			for (String parentId : parentIdList)
			{
				allDescendantsSet.addAll(exploreService.getAllDescendantConcepts(parentId));
			}
			Set<String> allDescendantsConceptIdSet = new LinkedHashSet<>();
			for (Concept cpt : allDescendantsSet) {
				allDescendantsConceptIdSet.add(cpt.getId());
			}
			Iterator<Relationship> itr = searchResultRelationship.iterator();
			while(itr.hasNext()) {
				String sctid = itr.next().getSourceConcept().getId();
				if(!allDescendantsConceptIdSet.contains(sctid) && excludeConcept == false)
				{
					itr.remove();
				} else if(allDescendantsConceptIdSet.contains(sctid) && excludeConcept == true) {
					itr.remove();
				}
			}
			return searchResultRelationship;
		}
		else
			return Collections.emptyList();
	}

	public List<String> getRelationShipType(){
		Logger logger = LogManager.getLogger(SearchService.class);
		try {
			relationTypeSet=lookupAgent.getRelationType();
		} catch (IOException | org.apache.lucene.queryparser.classic.ParseException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return Collections.emptyList();
		}
		return relationTypeSet;
	}

	public Set<String> getSemanticTags(){
		Logger logger = LogManager.getLogger(SearchService.class);
		try {
			if(updateSematicTag){
				semanticTagSet=lookupAgent.getSemanticTags();
				updateSematicTag=false;
			}else if(null==semanticTagSet || semanticTagSet.isEmpty())
				semanticTagSet=lookupAgent.getSemanticTags();
		}catch (IOException | org.apache.lucene.queryparser.classic.ParseException e){
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return Collections.emptySet();
		}catch(Exception e){
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return Collections.emptySet();
		}
		return semanticTagSet;
	}

}


