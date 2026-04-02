import { Handle, Position, type NodeProps, type Node } from '@xyflow/react';
import type { WorkflowNodeData } from '../../types';
import './nodes.css';

type InputNodeType = Node<WorkflowNodeData, 'inputNode'>;

export function InputNode({ data, selected }: NodeProps<InputNodeType>) {
  return (
    <div className={`workflow-node input-node ${selected ? 'selected' : ''}`}>
      <div className="node-header">
        <span className="node-icon">&#x2709;</span>
        <span className="node-label">{data.label}</span>
      </div>
      <Handle type="source" position={Position.Bottom} className="node-handle" />
    </div>
  );
}
