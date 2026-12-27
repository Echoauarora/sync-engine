package com.lzd.sync.meta;


import java.util.List;

/**
 * 一张表的同步元数据
 * name 表名（源库与目标库同名）
 * pk 主键列名
 * columns 参与同步的列，第0列必须是主键
 */
public record TableMeta(String name, String pk, List<String> columns) {
    public TableMeta{
        //record的紧凑构造器，不能写参数，是编译器自动补this.=...
        if (name == null || name.isBlank()){
            //isBlank看的是里面是不是有非空字符，isEmpty看的是长度是否为0
            throw new IllegalArgumentException("表名不能为空");
        }
        if(columns == null || columns.isEmpty()){
            throw new IllegalArgumentException("columns不能为空："+name);
        }
        if(!pk.equals(columns.getFirst())){
            throw new IllegalArgumentException("pk必须是主键，colunm的第0列必须是主键"+pk+",实际上是"+columns.getFirst());
        }

    }
}
/**
 * 1.为什么我要用record而不用普通类+lombok？
 * 因为record本身是不可变值对象，字段、构造器，equals/hashcode/toString全自动，一行顶十行
 * 2.Compact constructor做校验：public Tablemeta{}这种写法不用写参数列表，直接校验参数列表
 * 校验完后会自动赋值给字段。配置写错在启动时就抛异常了，而不是跑一半才发现列名字写错了
 * 3.columns.getFirst（）：java21的SequenceCollection，等价于columns.get(0),但语义更清楚
 */
