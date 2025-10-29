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

import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.DATA_DIR;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REFINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.REL_TYPE_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SEMINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SIMPLE_MAP_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.SNOINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.TCINDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.RELATION_INDEX;
import static in.cdac.medinfo.csnotk.csnolib.commons.Constants.IDENTIFIER_INDEX;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import in.cdac.medinfo.csnotk.csnolib.factory.IndexReaderFactory;
import in.cdac.medinfo.csnotk.csnolib.util.PropertyReader;
//Logs
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import in.cdac.medinfo.csnotk.csnolib.util.LoggerUtility;

/**
 * Utility class providing common methods and objects for Lucene Index functionality
 * is provided by this class.
 */
public class LuceneUtility implements Serializable{

	private static final long serialVersionUID = 1L;

	public static final String INVALID_PARAMETER = "INVALID PARAMETER";
	public static final String E_MMM_DD_HH_MM_SS_Z_YYYY = "E MMM dd HH:mm:ss Z yyyy";
	public static final String AND = " AND ";

	public static IndexWriter indexWriter = null;
	public static IndexWriterConfig indexConfig = null;
	public static Directory indexDirectory = null;
	protected static HashMap<String, String> relationTypeMap = new HashMap<>();

	private static Analyzer analyzer = null;
	private static IndexReaderFactory indexReaderFactory = IndexReaderFactory.getInstance();

	public static SearchIndex searchAgent = new SearchIndex();

	/**
	 * Returns {@link IndexWriter} object.
	 *
	 * @param refsetId Identifier of Refset
	 * @return object of {@link IndexWriter}.
	 * @throws IOException if any error occurs while processing.
	 */
	public static IndexWriter getIndexWriter(String refsetId) throws IOException {
		if (indexWriter == null) {
			indexWriter = new IndexWriter(getIndexDirectoryToWrite(refsetId), getIndexConfig());
		}
		return indexWriter;
	}

	/**
	 * Returns {@link IndexReader} object.
	 *
	 * @param refsetId Identifier of Refset
	 * @return instance of {@link IndexReader}.
	 * @throws IOException if any error occurs while processing.
	 */
	public static IndexReader getIndexReader(String refsetId) throws IOException {
		return indexReaderFactory.getIndexReader(refsetId);
	}

	/**
	 * Returns {@link IndexSearcher} object.
	 *
	 * @param reader instance of {@link IndexReader} .
	 * @return {@link IndexSearcher}.
	 */
	public static IndexSearcher getIndexSearcher(IndexReader reader) {
		return new IndexSearcher(reader);
	}

	/**
	 * Returns {@link Analyzer} object.
	 *
	 * @return {@link Analyzer}.
	 */
	public static Analyzer getAnalyzer() {
		if (analyzer == null) {
			analyzer = new SpecialCharAnalyzer();
		}
		return analyzer;
	}

	/**
	 * Returns {@link IndexWriterConfig} object.
	 *
	 * @return {@link IndexWriterConfig}.
	 */
	private static IndexWriterConfig getIndexConfig() {
		if (indexConfig == null) {
			indexConfig = new IndexWriterConfig(getAnalyzer());
		}
		return indexConfig;
	}

	/**
	 * Returns index directory location to write the files.
	 *
	 * @param refsetId Identifier of Refset
	 * @return {@link Directory}.
	 * @throws IOException if any error occurs while processing.
	 */
	private static Directory getIndexDirectoryToWrite(String refsetId) throws IOException {
        Logger logger = LogManager.getLogger(LuceneUtility.class);
		if (indexDirectory == null) {
			PropertyReader.loadSystemProperties();
			try {
				if (refsetId == null)
					indexDirectory = FSDirectory
							.open(Paths.get(new File(PropertyReader.getProperty(DATA_DIR) + File.separator + SNOINDEX)
									.getAbsolutePath()));
				if (SIMPLE_MAP_INDEX.equals(refsetId) || SNOINDEX.equals(refsetId) || RELATION_INDEX.equals(refsetId)
						|| TCINDEX.equals(refsetId) || SEMINDEX.equals(refsetId) || REL_TYPE_INDEX.equals(refsetId)
						|| IDENTIFIER_INDEX.equals(refsetId))
					indexDirectory = FSDirectory
							.open(Paths.get(new File(PropertyReader.getProperty(DATA_DIR) + File.separator + refsetId)
									.getAbsolutePath()));
				else
					indexDirectory = FSDirectory
							.open(Paths.get(new File(PropertyReader.getProperty(DATA_DIR) + File.separator + REFINDEX)
									.getAbsolutePath()));
			} catch (IOException e) {

				logger.info(LoggerUtility.Log, "Creating sub directory on WinNTFileSystem");
				StackTraceElement[] arrStackTraceElement = e.getStackTrace();
				if (arrStackTraceElement[0].getClassName().equals("java.io.WinNTFileSystem")) {
					try {
						if (refsetId == null || SNOINDEX.equals(refsetId) || RELATION_INDEX.equals(refsetId)
								|| TCINDEX.equals(refsetId) || SEMINDEX.equals(refsetId) || IDENTIFIER_INDEX.equals(refsetId)
								|| SIMPLE_MAP_INDEX.equals(refsetId) || REL_TYPE_INDEX.equals(refsetId))
							new File(PropertyReader.getProperty(DATA_DIR) + File.separator + refsetId).mkdir();
						else
							new File(PropertyReader.getProperty(DATA_DIR) + File.separator + REFINDEX).mkdir();
						getIndexDirectoryToWrite(refsetId);
					} catch (IOException ie) {
						throw new IOException("Failed to create sub directory on WinNTFileSystem");
					}
				} else
					throw new IOException(e);
			}
		}
		return indexDirectory;
	}

}
