import { Handle, Position, type NodeProps, type Node } from '@xyflow/react';
import type { WorkflowNodeData, LLMNodeConfig } from '../../types';
import './nodes.css';

type LLMNodeType = Node<WorkflowNodeData, 'llmNode'>;

export function LLMNode({ data, selected }: NodeProps<LLMNodeType>) {
  const config = data.config as LLMNodeConfig;
  return (
    <div className={`workflow-node llm-node ${selected ? 'selected' : ''}`}>
      <Handle type="target" position={Position.Top} className="node-handle" />
      <div className="node-header">
        <span className="node-icon">&#x1F916;</span>
        <span className="node-label">{data.label}</span>
      </div>
      <div className="node-body">
        <span className="node-meta">{config.model}</span>
      </div>
      <Handle type="source" position={Position.Bottom} className="node-handle" />
    </div>
  );
}
