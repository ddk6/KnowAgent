import { Handle, Position, type NodeProps, type Node } from '@xyflow/react';
import type { WorkflowNodeData } from '../../types';
import './nodes.css';

type EndNodeType = Node<WorkflowNodeData, 'endNode'>;

export function EndNode({ data, selected }: NodeProps<EndNodeType>) {
  return (
    <div className={`workflow-node end-node ${selected ? 'selected' : ''}`}>
      <Handle type="target" position={Position.Top} className="node-handle" />
      <div className="node-header">
        <span className="node-icon">&#x2714;</span>
        <span className="node-label">{data.label}</span>
      </div>
    </div>
  );
}
