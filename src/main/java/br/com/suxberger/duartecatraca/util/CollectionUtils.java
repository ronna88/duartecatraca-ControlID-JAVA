package br.com.suxberger.duartecatraca.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CollectionUtils {

	@SuppressWarnings("unchecked")
	public static <T> List<?> listOf(T... objs) {
		if (objs == null) {
			return Collections.emptyList();
		}
		return Arrays.stream(objs).collect(Collectors.toList());
	}
}
