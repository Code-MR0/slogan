# 乐观锁并发编辑保护

## ADDED Requirements

### Requirement: 编辑保存时校验 updatedTime
表设计和接口设计的编辑保存操作 SHALL 校验请求中携带的 `updatedTime` 与数据库中当前记录的 `updated_time` 是否一致。如果不一致，SHALL 返回 HTTP 409 Conflict，并在响应体中包含数据库中的最新数据。

#### Scenario: 保存时无并发冲突
- **WHEN** 用户加载编辑页时获取 updatedTime=T1，编辑后提交保存
- **AND** 数据库中该记录的 updated_time 仍为 T1（无他人修改）
- **THEN** 系统正常保存，返回 HTTP 200

#### Scenario: 保存时检测到并发冲突
- **WHEN** 用户加载编辑页时获取 updatedTime=T1，但数据库中该记录的 updated_time 已被其他人更新为 T2（T2 > T1）
- **AND** 用户提交保存请求
- **THEN** 系统返回 HTTP 409 Conflict，响应体包含数据库中最新数据，前端提示"数据已被他人更新"

#### Scenario: 用户覆盖自己的草稿
- **WHEN** 同一用户连续两次保存（第一次保存成功更新 updatedTime=T2，第二次携带 updatedTime=T2）
- **THEN** 第二次保存正常通过（因为 T2 与数据库一致，仅检查他人修改）
