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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DATA_DIR;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SNOINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TCINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.MAP_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REL_TYPE_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SIMPLE_MAP_INDEX;

import java.nio.file.Files;

import in.cdac.medinfo.csnotk.csnolib.util.ClosureBuilderAgent;
import in.cdac.medinfo.csnotk.csnolib.luceneindexutils.IndexCreationDeletion;
import in.cdac.medinfo.csnotk.csnolib.commons.Constants;
import in.cdac.medinfo.csnotk.csnolib.commons.DBSchemaMapping;
import in.cdac.medinfo.csnotk.csnolib.commons.EnumProperties;
import in.cdac.medinfo.csnotk.csnolib.db.QueryManager;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;


/**
 * Provides methods for index creation.
 *
 */
public class ImportService implements Serializable{
	private static final long serialVersionUID = 1L;
	private static final String REFSET = "Refset";
	private static final String TERMINOLOGY = "Terminology";
	private static final String DER2_C_REFSET = "x?(der|rel)2_[sci]*Refset_(.*)";
	private static final String PLEASE_WAIT_FOR_DB_CREATION = "Please wait for db creation...";
	private static final String DATABASE_CREATED_SUCCESSFULLY = "Database created successfully.";
	private static final String WRONG_PATH_PROVIDED_FOR_REFSET_FILE = "Wrong path provided for refset file :";
	private static final String WRONG_PATH_PROVIDED_FOR_SIMPLE_MAP_REFSET_FILE = "Wrong path provided for Simple Map Refset file :";
	private static final String WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_RELEASE_FILES = "Wrong directory provided for SNOMED CT release files";
	private static final String WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_EXTENSION_RELEASE_FILES = "Wrong directory provided for SNOMED CT Extension release files";
	private static final String ALL_INDEX_GENERATION_FINISHED = "Index generation finished.";
	private IndexCreationDeletion indexAgent = new IndexCreationDeletion();

	/**
	 * Checks whether RF2 file contains records or not
	 * @param file File object pointing to RF2 file
	 */
	private boolean RF2FileHasRecords( File file ) {
		Logger logger = LogManager.getLogger(ImportService.class);
		boolean fileHasRecords=false;
		try(BufferedReader br = new BufferedReader(new FileReader(file))) {
			br.readLine(); // skip first line of file
			String line = br.readLine(); // reading second line of file
			if(line!=null){ // if second line not null then it has data
				fileHasRecords = true;
			}
		} catch (FileNotFoundException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		} catch (IOException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return fileHasRecords;
	}


	/**
	 * The method will configure the properties to default values
	 * */

	public void init()
	{

		init(EnumProperties.DATA_PATH.getValue(),EnumProperties.ERROR_LOG_PATH.getValue(),Integer.parseInt(EnumProperties.SEARCH_RETURNLIMIT_VAL.getValue()),Integer.parseInt(EnumProperties.SUGGEST_RETURNLIMIT_VAL.getValue()),Integer.parseInt(EnumProperties.TOP_SUGGEST_RETURNLIMIT_VAL.getValue()));

	}

	/**
	 * The method will configure properties by values provided in parameters
	 * @param dataDir location for database and lucene index.
	 * @param errorLogDir location for logs.
	 * @param searchReturnlimit maximum number record from which search should be perform example: 10000
	 * @param suggestReturnlimit maximum  number of record from which suggest should be perform example: 500
	 * @param topSuggestReturnlimit maximum number of top suggestions that would be return in suggestion list example: 50
	 */

	public void init(String dataDir, String errorLogDir, Integer searchReturnlimit , Integer suggestReturnlimit, Integer topSuggestReturnlimit)
	{
		PropertyReader.loadSystemProperties();

		if(null==dataDir)
			dataDir=EnumProperties.DATA_PATH.getValue();

		File file=new File(dataDir);
		if(!file.exists()){
			dataDir=file.getAbsolutePath();
		}
		PropertyReader.setProperty(Constants.DATA_DIR, dataDir);

		if(null==errorLogDir)
			errorLogDir=EnumProperties.ERROR_LOG_PATH.getValue();

		file=new File(errorLogDir);
		if(!file.exists()){
			errorLogDir=file.getAbsolutePath();
		}
		PropertyReader.setProperty(Constants.ERROR_LOG_DIR, errorLogDir);
		//Setting up system variable 'error_log_dir' for log4j
		System.setProperty("error_log_dir", errorLogDir);



		if(null==searchReturnlimit)
			PropertyReader.setProperty(Constants.SEARCH_RETURNLIMIT , EnumProperties.SEARCH_RETURNLIMIT_VAL.getValue());
		else
			PropertyReader.setProperty(Constants.SEARCH_RETURNLIMIT , Integer.toString(searchReturnlimit));


		if(null==suggestReturnlimit)
			PropertyReader.setProperty(Constants.SUGGEST_RETURNLIMIT , EnumProperties.SUGGEST_RETURNLIMIT_VAL.getValue());
		else
			PropertyReader.setProperty(Constants.SUGGEST_RETURNLIMIT , Integer.toString(suggestReturnlimit));

		if(null==topSuggestReturnlimit)
			PropertyReader.setProperty(Constants.TOP_SUGGEST_RETURNLIMIT , EnumProperties.TOP_SUGGEST_RETURNLIMIT_VAL.getValue());
		else
			PropertyReader.setProperty(Constants.TOP_SUGGEST_RETURNLIMIT , Integer.toString(topSuggestReturnlimit));


	}
	/**
	 * This method creates SNOMED CT database
	 * @param snomedIntDirPath Directory path for SNOMED CT International Release directory path example: G:\SnomedCT_InternationalRF2_PRODUCTION_20170731T150000Z\Snapshot
	 * @param overridedb will override database and index if true. It should be false after database creation process
	 */

	public boolean createSNOMEDdb(String snomedIntDirPath, boolean overridedb){
		Logger logger = LogManager.getLogger(ImportService.class);
		if(!overridedb)
		{
			return false;
		}
		String conceptFile=null;
		String descriptionFile=null;
		String relationshipFile=null;
		String refsetLangFile=null;
		String textdefinitionFile=null;
		String concreteRelationshipFile=null;
		PropertyReader.loadSystemProperties();
		File snomedIntDir = new File(snomedIntDirPath);
		if(!snomedIntDir.exists())
		{
			logger.error(LoggerUtility.ConsoleWithException, WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_RELEASE_FILES);
			return false;
		}

		File[] filesTerminology = new File(snomedIntDirPath+File.separator+TERMINOLOGY).listFiles();
		if(filesTerminology==null){
			logger.error(LoggerUtility.ConsoleWithException, WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_RELEASE_FILES);
			return false;
		}
		else{
			for (File file : filesTerminology) {


				if(file.getName().matches("sct2_Concept(.*)"))
				{
					conceptFile=file.getAbsolutePath();
				}
				if(file.getName().matches("sct2_Description(.*)"))
				{
					descriptionFile=file.getAbsolutePath();
				}
				if(file.getName().matches("sct2_RelationshipConcreteValues(.*)"))
				{
					if(RF2FileHasRecords( file ))
						concreteRelationshipFile=file.getAbsolutePath();

					continue;
				}
				if(file.getName().matches("sct2_Relationship(.*)"))
				{
					relationshipFile=file.getAbsolutePath();
				}
				if(file.getName().matches("sct2_TextDefinition(.*)"))
				{
					textdefinitionFile=file.getAbsolutePath();
				}
			}

			File[] filesRefset = new File(snomedIntDirPath+File.separator+REFSET+File.separator+"Language").listFiles();
			for (File file : filesRefset) {
				if(file.getName().matches(DER2_C_REFSET))
					refsetLangFile=file.getAbsolutePath();
			}
			if(conceptFile==null || descriptionFile==null || relationshipFile==null || refsetLangFile==null){

				logger.error(LoggerUtility.ConsoleWithException, WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_RELEASE_FILES);
				return false;
			}

			logger.info(LoggerUtility.ConsoleWithLog, PLEASE_WAIT_FOR_DB_CREATION);
			QueryManager qm = new QueryManager();
			try {
				qm.createSNOMEDdb(conceptFile, descriptionFile, relationshipFile, refsetLangFile,textdefinitionFile,concreteRelationshipFile);
				ClosureBuilderAgent generator = new ClosureBuilderAgent();
				generator.setrelFile(relationshipFile);
				generator.buildClosureTable(false);
				logger.info(LoggerUtility.ConsoleWithLog, DATABASE_CREATED_SUCCESSFULLY);

				if(deleteDataDirectory(PropertyReader.getProperty(Constants.DATA_DIR))){
					boolean indexGenerated = false;
					if(concreteRelationshipFile==null) {
						indexGenerated = indexAgent.createIndex(null,null,true,false);
					}
					else {
						indexGenerated = indexAgent.createIndex(null,null,true,true);
					}

					if( indexGenerated )
						logger.info(LoggerUtility.ConsoleWithLog, ALL_INDEX_GENERATION_FINISHED);

					return indexGenerated;
				}
				else
					return false;
			} catch(SecurityException e){
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
				return false;
			}catch (Exception e) {
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
				return false;
			}
		}
	}


	/**
	 * This method creates database for given refsets
	 * @param refsetFilePath file path for refset example: G:/SnomedCT_GPFPICPC2_PRODUCTION_20171018T120000Z/Snapshot/Refset/Content/der2_Refset_SimpleSnapshot_INT_20170731.txt
	 * @param overridedb will override database and index if true. It should be false after database creation process
	 */

	public boolean createRefsetdb(String refsetFilePath, boolean overridedb)
	{
		Logger logger = LogManager.getLogger(ImportService.class);
		if(!overridedb)
			return false;
		File refFile;
		String refsetId = null;
		Set<String> moduleIdSet=new LinkedHashSet<>();
		refFile= new File(refsetFilePath);
		if(!refFile.exists())
		{
			logger.error(LoggerUtility.ConsoleWithException, "{}{}", WRONG_PATH_PROVIDED_FOR_REFSET_FILE,refsetFilePath);
			return false;
		}
		if(refFile.getName().matches(DER2_C_REFSET)){
			return false;
		}
		QueryManager qm =new QueryManager();

		try {
			BufferedReader in = new BufferedReader(new FileReader(refFile));
			in.readLine();
			String[] tokens = in.readLine().split("\t");
			refsetId=tokens[4];
			String line=null;
			for(int i=0;i<15;i++){
				line=in.readLine();
				if(line!=null)
					moduleIdSet.add(line.split("\t")[3]);
				else
					break;
			}
			in.close();
			logger.info(LoggerUtility.ConsoleWithLog, "Please wait for refset db creation : {}",refsetId);
			qm.createRefsetdb(refsetId, refFile.getAbsolutePath(),moduleIdSet);
			logger.info(LoggerUtility.ConsoleWithLog, "Refset database created successfully.");

			checkIndex(refsetId);
			boolean indexGenerated = indexAgent.createIndex(refsetId,null,true,false);
			if( indexGenerated )
				logger.info(LoggerUtility.ConsoleWithLog, ALL_INDEX_GENERATION_FINISHED);

			return indexGenerated;

		} catch (Exception e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		}
	}

	/**
	 * This method creates database for given refsets
	 * @param refsetFilePath list of file path for refset example: G:/SnomedCT_GPFPICPC2_PRODUCTION_20171018T120000Z/Snapshot/Refset/Content/der2_Refset_SimpleSnapshot_INT_20170731.txt
	 * @param moduleIdSet list of modules
	 * @param forCRefset creates table for crefset if true, else for refset
	 */
	private boolean createRefsetdbAndModuleSet(List<String> refsetContent, Set<String> moduleIdSet, boolean forCRefset){
		// TO DO : Improve logic here
		Logger logger = LogManager.getLogger(ImportService.class);
		File refFile;
		String refsetId = null;
		QueryManager qm = new QueryManager();
		if(refsetContent.isEmpty())
			return false;
		try {
			// get moduleid
			BufferedReader in = new BufferedReader(new FileReader(refsetContent.get(0)));
			in.readLine();
			String line=null;
			for(int i=0;i<15;i++){
				line=in.readLine();
				if(line!=null)
					moduleIdSet.add(line.split("\t")[3]);
				else
					break;
			}
			in.close();
		} catch (Exception e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		}
		for(String refsetFilePath:refsetContent){
			refFile= new File(refsetFilePath);
			if(!refFile.exists())
			{
				logger.error(LoggerUtility.ConsoleWithException,"{}{}", WRONG_PATH_PROVIDED_FOR_REFSET_FILE,refsetFilePath);
				return false;
			}
			try{
				// get refset id
				BufferedReader in = new BufferedReader(new FileReader(refFile));
				in.readLine();
				String[] tokens = in.readLine().split("\t");
				refsetId=tokens[4];
				in.close();
				// creating reset id db
				if(!forCRefset)
					qm.createRefsetdb(refsetId, refFile.getAbsolutePath(),moduleIdSet);
				else
					qm.createcRefsetdb(refsetId, refFile.getAbsolutePath(),moduleIdSet);

			} catch (Exception e) {
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
				return false;
			}
		}
		return true;
	}


	/**
	 * This method creates SNOMED CT extension database
	 * @param snomedExtDirPath Directory path for SNOMED CT extension Release directory path example: G:\SnomedCT_InternationalRF2_PRODUCTION_20170731T150000Z\Snapshot
	 * @param overridedb will override database and index if true. It should be false after database creation process
	 */

	public boolean createExtensiondb(String snomedExtDirPath, boolean overridedb){
		Logger logger = LogManager.getLogger(ImportService.class);
		if(!overridedb){
			return false;
		}

		Set<String> moduleIdSet=new LinkedHashSet<>();
		String conceptFile=null;
		String descriptionFile=null;
		String concreteRelationshipFile=null;
		String relationshipFile=null;
		String refsetLangFile=null;
		String identifierFile=null;

		PropertyReader.loadSystemProperties();
		File snomedExtDir = new File(snomedExtDirPath);
		if(!snomedExtDir.exists()){
			logger.error(LoggerUtility.ConsoleWithException, WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_EXTENSION_RELEASE_FILES);
			return false;
		}

		File[] filesTerminology = new File(snomedExtDirPath+File.separator+TERMINOLOGY).listFiles();
		for (File file : filesTerminology) {
			if(file.getName().matches(".*sct2_Concept(.*)")){
				conceptFile=file.getAbsolutePath();
			}
			if(file.getName().matches(".*sct2_Description(.*)")){
				descriptionFile=file.getAbsolutePath();
			}
			if(file.getName().matches(".*sct2_RelationshipConcreteValues(.*)")){
				if(RF2FileHasRecords(file))
					concreteRelationshipFile=file.getAbsolutePath();

				continue;
			}
			if(file.getName().matches(".*sct2_Relationship(.*)")){
				relationshipFile=file.getAbsolutePath();
			}
			if(file.getName().matches("x?(sct|rel)2_Identifier_(.*)")){
				if(RF2FileHasRecords(file))
					identifierFile=file.getAbsolutePath();
			}


		}

		File[] filesRefset = new File(snomedExtDirPath+File.separator+REFSET+File.separator+"Language").listFiles();
		for (File file : filesRefset) {
			if(file.getName().matches(DER2_C_REFSET))
				refsetLangFile=file.getAbsolutePath();
		}
		if(conceptFile==null || descriptionFile==null || relationshipFile==null || refsetLangFile==null){
			logger.error(LoggerUtility.ConsoleWithException, WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_EXTENSION_RELEASE_FILES);
			return false;
		}
		// To get ModuleID of extension
		try {
			BufferedReader in = new BufferedReader(new FileReader(conceptFile));
			in.readLine();
			String line=null;
			for(int i=0;i<15;i++){
				line=in.readLine();
				if(line!=null)
					moduleIdSet.add(line.split("\t")[3]);
				else
					break;
			}
			in.close();
		} catch (Exception e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		}
		logger.info(LoggerUtility.ConsoleWithLog, PLEASE_WAIT_FOR_DB_CREATION);
		QueryManager qm = new QueryManager();
		try {
			qm.createExtensiondb(moduleIdSet, conceptFile, descriptionFile, relationshipFile, refsetLangFile, concreteRelationshipFile, identifierFile);

		} catch (Exception e) {
			// Log the Exception
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		}
		List <String> refsetContent=new ArrayList<>();
		List <String>  cRefsetContent=new ArrayList<>();
		List<String> skipRefsetContent=new ArrayList<>();
		Set<String> rmoduleIdSet=new LinkedHashSet<>();
		Set<String> crmoduleIdSet=new LinkedHashSet<>();
		File[] filesRefset_content = new File(snomedExtDirPath+File.separator+REFSET+File.separator+"Content").listFiles();
		try{
			for (File file : filesRefset_content) {
				if((file.getName().matches(".*der2_Refset_(.*)"))){
					if(RF2FileHasRecords(file)){
						refsetContent.add(file.getAbsolutePath());
					}
					else
						skipRefsetContent.add(file.getName());
				}
				else if((file.getName().matches(DER2_C_REFSET))){
					if(RF2FileHasRecords(file)){
						cRefsetContent.add(file.getAbsolutePath());
					}
					else
						skipRefsetContent.add(file.getName());

				}

			}
			if(skipRefsetContent!=null){
				for(String f:skipRefsetContent)
					logger.info(LoggerUtility.ConsoleWithLog, "Skipped RefestFile : {}",f);
			}

			//To get ModuleID of Refset
			if(!(refsetContent.isEmpty())&&refsetContent!=null)
				createRefsetdbAndModuleSet(refsetContent,rmoduleIdSet,false);

			if(!cRefsetContent.isEmpty())
				createRefsetdbAndModuleSet(cRefsetContent,crmoduleIdSet,true);

			ClosureBuilderAgent generator = new ClosureBuilderAgent();
			//Create temporary relationship file and fetch its path
			String filePath = qm.exportRelationshipTableAndDeleteTCTable();
			if( filePath.equals("Error") ) {
				logger.error(LoggerUtility.Exception, "Error creating temporary file");
				return false;
			}
			generator.setrelFile(filePath);
			generator.buildClosureTable(true);
			//Delete temporary file
			qm.deleteRelationshipTempFile(filePath);

			logger.info(LoggerUtility.ConsoleWithLog, DATABASE_CREATED_SUCCESSFULLY);

		} catch (Exception e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		if(checkIndex(Constants.SNOINDEX) && checkIndex(Constants.RELATION_INDEX) && checkIndex(Constants.TCINDEX)){
			boolean indexGenerated = true;
			if(concreteRelationshipFile==null)
				indexGenerated = indexAgent.createIndex(null,moduleIdSet, (identifierFile!=null) ? true : false, false);
			else
				indexGenerated = indexAgent.createIndex(null,moduleIdSet, (identifierFile!=null) ? true : false, true);
			if(! cRefsetContent.isEmpty())
				indexGenerated = indexGenerated && indexAgent.createIndex(DBSchemaMapping.cREFSET,crmoduleIdSet,false,false);
			if(!refsetContent.isEmpty())
				indexGenerated = indexGenerated && indexAgent.createIndex(DBSchemaMapping.REFSET, rmoduleIdSet,false,false);

			if( indexGenerated ) {
				indexAgent.addExtensionDetailsForIndexing( moduleIdSet );
				logger.info(LoggerUtility.ConsoleWithLog, ALL_INDEX_GENERATION_FINISHED);
			}

			return indexGenerated;
		}
		else
			return false;
	}


	public boolean createSimpleMapdb(String snomedIntDirPath, boolean overridedb) {
		Logger logger = LogManager.getLogger(ImportService.class);

		if(!overridedb)
			return false;
		String mapfile=null;
		File snapshot;
		Set<String> moduleIdSet = new LinkedHashSet<>();
		String moduleId=null;
		snapshot= new File(snomedIntDirPath);
		if(!snapshot.exists())
		{
			logger.error(LoggerUtility.ConsoleWithException, "{}{}",WRONG_PATH_PROVIDED_FOR_SIMPLE_MAP_REFSET_FILE,snomedIntDirPath);
			return false;
		}
		if(snapshot.isDirectory())
		{
			File[] filesRefset = new File(snapshot + File.separator + REFSET + File.separator + "Map").listFiles();
			if (filesRefset == null) {
				logger.error(LoggerUtility.ConsoleWithException, "{}{}",WRONG_PATH_PROVIDED_FOR_SIMPLE_MAP_REFSET_FILE , snomedIntDirPath);
				return false;
			}
			for (File file : filesRefset) {
				if (file.getName().matches(".*der2_sRefset_SimpleMap(.*)"))
					mapfile = file.getAbsolutePath();
			}
		}
		else if(snapshot.isFile())
		{
			if (snapshot.getName().matches(".*der2_sRefset_SimpleMap(.*)"))
				mapfile = snapshot.getAbsolutePath();
		}
		QueryManager qm =new QueryManager();
		if(mapfile==null ){
			logger.error(LoggerUtility.ConsoleWithException, "{}{}",WRONG_PATH_PROVIDED_FOR_SIMPLE_MAP_REFSET_FILE , snomedIntDirPath);
			return false;
		}

		try {
			/* To get ModuleID of extension */
			try {
				BufferedReader in = new BufferedReader(new FileReader(mapfile));
				in.readLine();
				String data=in.readLine();
				in.close();
				if(data!=null)
				{
					moduleIdSet.add(data.split("\t")[3]);
					moduleId=data.split("\t")[3];
				}
				else
				{
					logger.error(LoggerUtility.ConsoleWithException, "Simple Map Refset file is empty");
					return false;
				}

			} catch (Exception e) {
				logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
				return false;
			}
			logger.info(LoggerUtility.ConsoleWithLog, "Please wait for simple map db creation... " );


			if (!qm.createSimpleMapdb(moduleId, mapfile)) {
				String descriptionFile = null;
				String descTermForExtension = null;
				File[] fileRefsets = new File(snapshot + File.separator + TERMINOLOGY).listFiles();
				for (File file : fileRefsets) {
					if (file.getName().matches("sct2_Description(.*)")) {
						descriptionFile = file.getAbsolutePath();
					}
				}
				if (descriptionFile != null) {
					String conceptId = null;

					try {
						BufferedReader in = new BufferedReader(new FileReader(descriptionFile));
						in.readLine();
						String line = null;
						while ((line = in.readLine()) != null) {
							conceptId = line.split("\t")[4];
							if (conceptId.equals(moduleId)) {
								descTermForExtension = line.split("\t")[7];
								break;
							}
						}

						in.close();
					} catch (Exception e) {
						logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
					}
				}
				String errorMsg = "SNOMED CT Extension database was not being created, please configure respective Extension then configure SimpleMapRefset ";
				if (descTermForExtension != null)
					errorMsg = errorMsg.concat(", Extension name to be configure : " + descTermForExtension);
				logger.error(LoggerUtility.ConsoleWithException, errorMsg);
				throw new Exception(errorMsg);

			}
			logger.info(LoggerUtility.ConsoleWithLog, "simple map database created successfully.");

			checkIndex(Constants.SIMPLE_MAP_INDEX);
			boolean indexGenerated = indexAgent.createIndex(DBSchemaMapping.SIMPLEMAP, moduleIdSet,true,false);
			if( indexGenerated )
				logger.info(LoggerUtility.ConsoleWithLog, ALL_INDEX_GENERATION_FINISHED);

			return indexGenerated;

		} catch (Exception e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		}

	}

	/**
	 * This method creates SNOMED CT Refset database
	 * @param snomedIntDirPath Directory path for SNOMED CT International Release directory path example: G:\SnomedCT_InternationalRF2_PRODUCTION_20170731T150000Z\Snapshot
	 * @param overridedb will override database and index if true. It should be false after database creation process
	 */

	public boolean createSNOMEDRefsetdb(String snomedIntDirPath,boolean overridedb){
		Logger logger = LogManager.getLogger(ImportService.class);
		if(!overridedb)
		{
			return false;
		}
		PropertyReader.loadSystemProperties();
		File snomedIntDir = new File(snomedIntDirPath);
		if(!snomedIntDir.exists())
		{
			logger.error(LoggerUtility.ConsoleWithException, WRONG_DIRECTORY_PROVIDED_FOR_SNOMED_CT_RELEASE_FILES);
			return false;
		}

		List <String> refsetContent=new ArrayList<>();
		List <String>  cRefsetContent=new ArrayList<>();
		List<String> skipRefsetContent=new ArrayList<>();
		Set<String> moduleIdSet=new LinkedHashSet<>();
		Set<String> crmoduleIdSet=new LinkedHashSet<>();
		File[] filesRefsetContent = new File(snomedIntDirPath+File.separator+REFSET+File.separator+"Content").listFiles();
		for (File file : filesRefsetContent) {
			if((file.getName().matches(".*der2_Refset_(.*)"))){
				if(RF2FileHasRecords(file)){
					refsetContent.add(file.getAbsolutePath());

				}
				else
					skipRefsetContent.add(file.getName());
			}
			else if((file.getName().matches(DER2_C_REFSET))){
				if(RF2FileHasRecords(file)){
					cRefsetContent.add(file.getAbsolutePath());
				}
				else
					skipRefsetContent.add(file.getName());
			}

		}
		if(skipRefsetContent!=null){
			for(String f:skipRefsetContent)
				logger.info(LoggerUtility.ConsoleWithLog, "Skipped RefestFile : {}",f);
		}

		try{

			if( cRefsetContent!=null && !( cRefsetContent.isEmpty())){
				logger.info(LoggerUtility.ConsoleWithLog, "Creating cRefset table");
				createRefsetdbAndModuleSet(cRefsetContent,crmoduleIdSet,true);
			}
			if(!refsetContent.isEmpty()){
				logger.info(LoggerUtility.ConsoleWithLog, "Creating Refset table");
				createRefsetdbAndModuleSet(refsetContent,moduleIdSet,false);
			}
			if(checkIndex(Constants.SNOINDEX) && checkIndex(Constants.RELATION_INDEX) && checkIndex(Constants.TCINDEX)){
				//Since && returns true if both statements are true
				boolean indexGenerated = true;
				if(!( cRefsetContent.isEmpty())&&  cRefsetContent!=null)
					indexGenerated = indexGenerated && indexAgent.createIndex(DBSchemaMapping.cREFSET,crmoduleIdSet,false,false);
				if(!(refsetContent.isEmpty()))
					indexGenerated = indexGenerated && indexAgent.createIndex(DBSchemaMapping.REFSET, moduleIdSet,false,false);

				if( indexGenerated )
					logger.info(LoggerUtility.ConsoleWithLog, ALL_INDEX_GENERATION_FINISHED);

				return indexGenerated;
			}
			else
				return false;
		}catch(SecurityException e){
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		}catch (Exception e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			return false;
		}
	}

	/**
	 * Check index directory empty or not; if not and write.lock present then delete
	 * write.lock it.
	 *
	 * @param indexDir {@link String} pass index dir name
	 */
	public boolean checkIndex(final String indexDir) {
		Logger logger = LogManager.getLogger(ImportService.class);
		if (indexDir == null)
			return false;
		PropertyReader.loadSystemProperties();
		StringBuilder indexDataDir = new StringBuilder(PropertyReader.getProperty(DATA_DIR));
		try {
			indexDataDir.append(File.separator + indexDir);
			File[] indexDirectoryData = new File(indexDataDir.toString()).listFiles();
			if (indexDirectoryData != null) {
				for (File indexFile : indexDirectoryData) {
					if ("write.lock".equalsIgnoreCase(indexFile.getName())) {
						indexFile.delete();
						break;
					}
				}
				return true;
			}
		} catch (SecurityException e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
			logger.error(LoggerUtility.Exception, "Access denied for {} directory" , indexDataDir);
		} catch (Exception e) {
			logger.error(LoggerUtility.Exception, LoggerUtility.createErrorMessage(e));
		}
		return false;
	}

	/**
	 * Delete data directory content at the time Creating International indexing
	 *
	 * @param dataDir -{@link String} dataDir path location
	 * @return {@link Boolean} True/False on the basis of job done
	 * @throws SecurityException If file/directory does not allow to delete.
	 * @throws IOException
	 */
	public boolean deleteDataDirectory(String dataDir) throws SecurityException, IOException {
		Logger logger = LogManager.getLogger(ImportService.class);
		boolean flag = false;
		PropertyReader.loadSystemProperties();
		if (null == dataDir)
			dataDir = EnumProperties.DATA_PATH.getValue();
		File[] directoryData = new File(dataDir).listFiles();
		if (directoryData != null) {
			for (File directory : directoryData) {
				if (TCINDEX.equalsIgnoreCase(directory.getName()) || REFINDEX.equalsIgnoreCase(directory.getName())
						|| SNOINDEX.equalsIgnoreCase(directory.getName())
						|| RELATION_INDEX.equalsIgnoreCase(directory.getName())
						|| MAP_INDEX.equalsIgnoreCase(directory.getName())
						|| SEMINDEX.equalsIgnoreCase(directory.getName())
						|| REL_TYPE_INDEX.equalsIgnoreCase(directory.getName())
						|| SIMPLE_MAP_INDEX.equalsIgnoreCase(directory.getName())) {
					if (directory.isDirectory()) {
						flag = deleteSubDirectory(directory);
						if (!flag) {
							logger.error(LoggerUtility.Exception, "Unable to delete {} directory from data directory is not deleted" , directory.getName());
							return false;
						} else
							logger.info(LoggerUtility.ConsoleWithLog, "Directory: {} deleted successfully " , directory.getName());
					} else {
						logger.error(LoggerUtility.Exception, "Unable to delete {}, it is not a directory." , directory.getName());
						return false;
					}
				}
			}

		}
		return true;
	}

	/**
	 * For Deleting the old index directory.
	 *
	 * @param file is file path for deleting the old created index directory.
	 * @throws IOException
	 */
	private boolean deleteSubDirectory(File subDirectory) throws SecurityException, IOException {
		File[] subDirectoryContent = subDirectory.listFiles();
		// This is needed for refsets, because RefIndex folder may contains multiple
		// directories with directory name as RefsetId
		for (File path : subDirectoryContent) {
			Files.delete(path.toPath());
		}
		return subDirectory.delete();
	}

}


