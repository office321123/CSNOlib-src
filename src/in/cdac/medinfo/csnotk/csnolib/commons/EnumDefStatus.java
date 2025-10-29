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
package in.cdac.medinfo.csnotk.csnolib.commons;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * If definition status is<br>
 * PRIMITIVE-refers to primitive concepts and returns the Concept id corresponding to Primitive from
 * SNOMED CT Component metadata hierarchy<br>
 * DEFINED- refers to fully defined concepts and returns the Concept id corresponding to Fully Defined from
 * SNOMED CT Component metadata hierarchy<br>
 */
public enum EnumDefStatus implements Serializable{
	PRIMITIVE("900000000000074008"),
	DEFINED("900000000000073002");

	private static final Map<String, EnumDefStatus> lookup = new ConcurrentHashMap<String, EnumDefStatus>();
    static
    {
        for (EnumDefStatus d : EnumDefStatus.values()){
            lookup.put(d.getValue(), d);
        }
    }

	private String value;

	private EnumDefStatus( String value) {
		this.value = value;
	}

	/**
	 * Returns the value associated with enumeration.
	 * @return {@link String} value for enumeration.
	 */
	public String getValue() {
		return value;
	}

	/**
	 * Sets value for enumeration.
	 * @param value {@link String} value to be set.
	 */
	public void setValue(String value) {
		this.value = value;
	}

	/**
	 * Returns enumeration for given string value.
	 * @param val {@link String} value for which enumeration is to be retrieve.
	 * @return {@link EnumDefStatus} enumeration for given string value
	 */
	public static EnumDefStatus getEnum(String val)
	{
		return lookup.get(val);
	}
	}
