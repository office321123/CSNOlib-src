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
package in.cdac.medinfo.csnotk.csnolib.model;

/**
 * Derivative is an abstract class inherited from {@link VersionedComponent} class
 * Reference sets are also part of Derivatives.
 */
public abstract class Derivative extends VersionedComponent
{
/**
 * Uniquely identifies a derivative or reference set member.
 */
	protected String id;
	/**
	 * Returns the derivative Id.
	 * @return id of Derivative.
	 */
	public String getId() {
		return id;
	}
	/**
	 * Sets the derivative id.
	 * @param id
	 * 			 identifier to uniquely identify a derivative.
	 */
	public void setId(String id) {
		this.id = id;
	}
	
}
