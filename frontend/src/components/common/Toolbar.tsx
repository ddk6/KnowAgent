import { useWorkflowStore } from '../../store/workflowStore';
import { useExecutionStore } from '../../store/executionStore';
import './Toolbar.css';

export function Toolbar() {
  const { workflowName } = useWorkflowStore();
  const { debugDrawerOpen, setDebugDrawerOpen } = useExecutionStore();

  return (
    <div className="toolbar">
      <div className="toolbar-left">
        <div className="toolbar-logo">
          <span className="logo-icon">P</span>
          <span className="logo-text">PaiAgent</span>
        </div>
        <span className="toolbar-workflow-name">{workflowName}</span>
      </div>
      <div className="toolbar-center">
        <button className="toolbar-btn">
          <span>+ 新建</span>
        </button>
        <button className="toolbar-btn">
          <span>&#x1F4E5; 加载</span>
        </button>
      </div>
      <div className="toolbar-right">
        <button className="toolbar-btn btn-primary" onClick={() => alert('工作流已保存')}>
          &#x1F4BE; 保存
        </button>
        <button
          className={`toolbar-btn btn-debug ${debugDrawerOpen ? 'active' : ''}`}
          onClick={() => setDebugDrawerOpen(!debugDrawerOpen)}
        >
          &#x1F41B; 调试
        </button>
        <button className="toolbar-btn btn-publish">&#x1F680; 发出</button>
        <div className="toolbar-user">
          <span className="user-avatar">A</span>
          <span className="user-name">admin</span>
        </div>
      </div>
    </div>
  );
}
