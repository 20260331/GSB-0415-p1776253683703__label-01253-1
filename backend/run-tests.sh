#!/bin/bash

# 稳驾到汽车租赁系统 - 测试运行脚本

echo "================================"
echo "  稳驾到汽车租赁系统 - 单元测试"
echo "================================"
echo ""

# 检查Maven是否安装
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven未安装，请先安装Maven"
    exit 1
fi

echo "📦 开始运行测试..."
echo ""

# 运行测试
mvn clean test

# 检查测试结果
if [ $? -eq 0 ]; then
    echo ""
    echo "================================"
    echo "✅ 所有测试通过！"
    echo "================================"
    echo ""
    echo "查看测试报告: target/surefire-reports/"
else
    echo ""
    echo "================================"
    echo "❌ 部分测试失败，请查看详细日志"
    echo "================================"
    exit 1
fi
