from __future__ import annotations

from typing import Annotated, Literal
from pydantic import BaseModel, Field, model_validator

Coordinate = Annotated[float, Field(ge=-1_000_000, le=1_000_000)]
Positive = Annotated[float, Field(gt=0, le=1_000_000)]


class Point2D(BaseModel):
    x: Coordinate
    y: Coordinate


class LineEntity(BaseModel):
    type: Literal["line"] = "line"
    start: Point2D
    end: Point2D

    @model_validator(mode="after")
    def endpoints_must_differ(self):
        if self.start == self.end:
            raise ValueError("Line start and end must be different.")
        return self


class CircleEntity(BaseModel):
    type: Literal["circle"] = "circle"
    center: Point2D
    radius: Positive


class RectangleEntity(BaseModel):
    type: Literal["rectangle"] = "rectangle"
    origin: Point2D
    width: Positive
    height: Positive


Entity = Annotated[
    LineEntity | CircleEntity | RectangleEntity,
    Field(discriminator="type"),
]


class CADDocument(BaseModel):
    name: str = Field(default="Untitled", min_length=1, max_length=120)
    units: Literal["mm"] = "mm"
    entities: list[Entity] = Field(default_factory=list, max_length=5000)
