package com.zynn.mrpanda.common;

import java.util.List;

/**
 * 对象转换通用接口
 * @param <L> 左对象
 * @param <R> 右对象
 */
public interface IConverter<L, R> {

    R toRight(L left);

    L toLeft(R right);

    List<L> toLeftList(List<R> rightList);

    List<R> toRightList(List<L> leftList);
}
