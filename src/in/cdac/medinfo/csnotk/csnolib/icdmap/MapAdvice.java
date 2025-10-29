/*******************************************************************************
 * Copyright 2016 Centre for Development of Advanced Computing(C-DAC), Pune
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
package in.cdac.medinfo.csnotk.csnolib.icdmap;

/**
 * Provides advice for a SNOMED CT to ICD-10 map.
 * It provides mapping advice with corresponding ICD-10 code and ICD-10 term
 */
public class MapAdvice {
	
	private String advice;
	private String target;
	private String term;
	
	/**
	 * Returns the mapping advice.
	 * @return
	 * map advice
	 */
	public String getAdvice() {
		return advice;
	}
	
	/**
	 * Sets the mapping advice.
	 * @param advice
	 * map advice
	 */
	public void setAdvice(String advice) {
		this.advice = advice;
	}
	
	/**
	 * Returns the mapping ICD-10 code.
	 * @return
	 * ICD-10 code
	 */
	public String getTarget() {
		return target;
	}
	
	/**
	 * Sets the mapping ICD-10 code.
	 * @param target
	 * ICD-10 code
	 */
	public void setTarget(String target) {
		this.target = target;
	}
	
	/**
	 * Returns the mapping ICD-10 term.
	 * @return
	 * ICD-10 term
	 */
	public String getTerm() {
		return term;
	}
	
	/**
	 * Sets the mapping ICD-10 term.
	 * @param term
	 * ICD-10 term
	 */
	public void setTerm(String term) {
		this.term = term;
	}

}
